/* Frontend Business Logic & UI Controller for Hotel Room Booking System (PS-33) */

// --- Model Definitions ---
class RoomCategory {
    constructor(id, name, baseTariff, maxOccupancy) {
        this.id = id;
        this.name = name;
        this.baseTariff = parseFloat(baseTariff);
        this.maxOccupancy = parseInt(maxOccupancy);
    }
}

class Room {
    constructor(id, roomNumber, categoryId, basePrice = null, isAvailable = true) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.categoryId = categoryId;
        this.basePrice = basePrice !== null ? parseFloat(basePrice) : null;
        this.isAvailable = isAvailable === true || isAvailable === 'true';
    }
}

class Booking {
    constructor(id, guestName, roomNumber, checkIn, checkOut, numberOfGuests, totalTariff, status = "ACTIVE") {
        this.id = id;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn; // String yyyy-mm-dd
        this.checkOut = checkOut; // String yyyy-mm-dd
        this.numberOfGuests = parseInt(numberOfGuests);
        this.totalTariff = parseFloat(totalTariff);
        this.status = status; // "ACTIVE" or "CANCELLED"
    }
}

// --- Business Logic Modules ---

const TariffCalculator = {
    calculate(room, category, checkInStr, checkOutStr, numberOfGuests) {
        const checkIn = new Date(checkInStr);
        const checkOut = new Date(checkOutStr);
        
        // Calculate nights
        const diffTime = checkOut.getTime() - checkIn.getTime();
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
        const nights = diffDays <= 0 ? 1 : diffDays;

        // Base Price override or category base tariff
        const basePrice = room.basePrice !== null ? room.basePrice : category.baseTariff;
        const baseTotal = basePrice * nights;

        // Seasonal Charge: Flat ₹500 if stay overlaps Dec, June, July or overlaps weekend (Fri/Sat)
        let seasonalCharge = 0;
        if (this.isPeakSeason(checkInStr, checkOutStr) || this.containsWeekend(checkInStr, checkOutStr)) {
            seasonalCharge = 500;
        }

        // Extra Guest charge: ₹1000 per extra guest above standard limit (2)
        let extraGuestCharge = 0;
        if (numberOfGuests > 2) {
            extraGuestCharge = (numberOfGuests - 2) * 1000;
        }

        const totalTariff = baseTotal + seasonalCharge + extraGuestCharge;

        return {
            nights,
            basePrice,
            baseTotal,
            seasonalCharge,
            extraGuestCharge,
            totalTariff
        };
    },

    isPeakSeason(startStr, endStr) {
        const start = new Date(startStr);
        const end = new Date(endStr);
        const current = new Date(start);
        
        while (current <= end) {
            const month = current.getMonth(); // 0-indexed (5 = June, 6 = July, 11 = December)
            if (month === 11 || month === 5 || month === 6) {
                return true;
            }
            current.setDate(current.getDate() + 1);
        }
        return false;
    },

    containsWeekend(startStr, endStr) {
        const start = new Date(startStr);
        const end = new Date(endStr);
        const current = new Date(start);
        
        while (current < end) { // check nights
            const day = current.getDay(); // 0 = Sunday, 5 = Friday, 6 = Saturday
            if (day === 5 || day === 6) {
                return true;
            }
            current.setDate(current.getDate() + 1);
        }
        return false;
    }
};

const BookingValidator = {
    validate(guestName, room, category, checkInStr, checkOutStr, numberOfGuests, activeBookings) {
        if (!guestName || guestName.trim() === "") {
            throw new Error("Guest name cannot be empty.");
        }

        const today = new Date();
        today.setHours(0,0,0,0);
        const checkIn = new Date(checkInStr);
        checkIn.setHours(0,0,0,0);
        const checkOut = new Date(checkOutStr);
        checkOut.setHours(0,0,0,0);

        if (isNaN(checkIn.getTime()) || isNaN(checkOut.getTime())) {
            throw new Error("Please enter valid dates.");
        }

        if (checkIn < today) {
            throw new Error("Check-in date cannot be in the past.");
        }

        if (checkOut <= checkIn) {
            throw new Error("Check-out date must be at least one day after check-in.");
        }

        const guests = parseInt(numberOfGuests);
        if (isNaN(guests) || guests <= 0) {
            throw new Error("Number of guests must be at least 1.");
        }

        if (guests > category.maxOccupancy) {
            throw new Error(`Guest count (${guests}) exceeds maximum occupancy (${category.maxOccupancy}) for this category.`);
        }

        if (!room.isAvailable) {
            throw new Error("Room is currently under maintenance.");
        }

        // Overlap Check
        const hasOverlap = activeBookings.some(b => {
            if (b.roomNumber === room.roomNumber && b.status === "ACTIVE") {
                const bIn = new Date(b.checkIn);
                const bOut = new Date(b.checkOut);
                return bIn < checkOut && bOut > checkIn;
            }
            return false;
        });

        if (hasOverlap) {
            throw new Error(`Room ${room.roomNumber} is already booked during these dates.`);
        }
    }
};

// --- Database State Manager ---

const API_BASE_URL = "http://localhost:8080/api";

const DataState = {
    categories: [],
    rooms: [],
    bookings: [],
    currentUser: null,

    // Category image assets map
    imagesMap: {
        "CAT-001": "room_standard.jpg",
        "CAT-002": "room_deluxe.jpg",
        "CAT-003": "room_suite.jpg"
    },

    async load() {
        try {
            // Fetch Categories
            const catsRes = await fetch(`${API_BASE_URL}/categories`);
            if (!catsRes.ok) throw new Error("Failed to fetch categories");
            const catsData = await catsRes.json();
            this.categories = catsData.map(c => new RoomCategory(c.categoryId, c.categoryName, c.baseTariff, c.maxOccupancy));

            // Fetch Rooms
            const roomsRes = await fetch(`${API_BASE_URL}/rooms`);
            if (!roomsRes.ok) throw new Error("Failed to fetch rooms");
            const roomsData = await roomsRes.json();
            this.rooms = roomsData.map(r => new Room(r.roomId, r.roomNumber, r.categoryId, r.basePrice, r.isAvailable));

            // Fetch Bookings
            const bkgsRes = await fetch(`${API_BASE_URL}/bookings`);
            if (!bkgsRes.ok) throw new Error("Failed to fetch bookings");
            const bkgsData = await bkgsRes.json();
            this.bookings = bkgsData.map(b => new Booking(b.bookingId, b.guestName, b.roomNumber, b.checkInDate, b.checkOutDate, b.numberOfGuests, b.totalTariff, b.bookingStatus));
        } catch (err) {
            console.error("Error loading data from backend:", err);
            throw err;
        }

        const storedUser = localStorage.getItem("h_current_user");
        if (storedUser) {
            this.currentUser = JSON.parse(storedUser);
        }
    },

    save() {
        // State is managed by the backend; we store only current user local session
        if (this.currentUser) {
            localStorage.setItem("h_current_user", JSON.stringify(this.currentUser));
        } else {
            localStorage.removeItem("h_current_user");
        }
    },

    async registerAccount(name, username, password, email) {
        const res = await fetch(`${API_BASE_URL}/members/register`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password, fullName: name, email })
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Registration failed.");
        }
        return await res.json();
    },

    async authenticate(username, password) {
        const res = await fetch(`${API_BASE_URL}/members/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password })
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Invalid username or password.");
        }
        return await res.json();
    },

    // Crud Category
    async addCategory(name, tariff, occupancy) {
        const id = "CAT-" + String(this.categories.length + 1).padStart(3, '0');
        const res = await fetch(`${API_BASE_URL}/categories`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ categoryId: id, categoryName: name, baseTariff: tariff, maxOccupancy: occupancy })
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Failed to create category.");
        }
        await this.load();
    },

    async deleteCategory(id) {
        const res = await fetch(`${API_BASE_URL}/categories/${id}`, {
            method: "DELETE"
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Cannot delete category as rooms are currently assigned to it.");
        }
        await this.load();
    },

    // Crud Room
    async addRoom(roomNumber, categoryId, priceOverride) {
        const basePrice = priceOverride !== "" ? parseFloat(priceOverride) : null;
        const res = await fetch(`${API_BASE_URL}/rooms`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ roomNumber, categoryId, basePrice, isAvailable: true })
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Failed to add room.");
        }
        await this.load();
    },

    async updateRoom(roomNumber, categoryId, priceOverride, isAvailable) {
        const basePrice = priceOverride !== "" ? parseFloat(priceOverride) : null;
        const res = await fetch(`${API_BASE_URL}/rooms/${roomNumber}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ roomNumber, categoryId, basePrice, isAvailable: isAvailable === true || isAvailable === 'true' })
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Failed to update room.");
        }
        await this.load();
    },

    async deleteRoom(roomNumber) {
        const res = await fetch(`${API_BASE_URL}/rooms/${roomNumber}`, {
            method: "DELETE"
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Cannot delete room with active bookings.");
        }
        await this.load();
    },

    async createBooking(guestName, roomNumber, checkIn, checkOut, numberOfGuests) {
        const res = await fetch(`${API_BASE_URL}/bookings`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ guestName, roomNumber, checkInDate: checkIn, checkOutDate: checkOut, numberOfGuests: parseInt(numberOfGuests) })
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Failed to create booking.");
        }
        const b = await res.json();
        await this.load();
        return new Booking(b.bookingId, b.guestName, b.roomNumber, b.checkInDate, b.checkOutDate, b.numberOfGuests, b.totalTariff, b.bookingStatus);
    },

    async cancelBooking(id) {
        const res = await fetch(`${API_BASE_URL}/bookings/${id}/cancel`, {
            method: "PUT"
        });
        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || "Failed to cancel booking.");
        }
        await this.load();
    }
};;

// --- UI View Controller ---

const UI = {
    selectedRoomToBook: null,
    searchCheckIn: "",
    searchCheckOut: "",
    searchGuests: 1,

    async init() {
        try {
            await DataState.load();
            this.setInitialDates();
            this.updateGuestsLimit();
            this.bindEvents();
            this.renderAll();

            // Check if user session is active on load
            if (DataState.currentUser) {
                this.showApp(DataState.currentUser);
            }
        } catch (err) {
            console.error("Failed to connect to backend server:", err);
            this.showToast("Failed to connect to backend server.", "error");
        }
    },

    setInitialDates() {
        const today = new Date();
        const tomorrow = new Date();
        tomorrow.setDate(today.getDate() + 2);
        
        const dateStr = (d) => d.toISOString().split('T')[0];
        
        document.getElementById("filter-check-in").value = dateStr(today);
        document.getElementById("filter-check-out").value = dateStr(tomorrow);
        document.getElementById("filter-guests").value = "2";

        this.syncSearchState();
    },

    syncSearchState() {
        this.searchCheckIn = document.getElementById("filter-check-in").value;
        this.searchCheckOut = document.getElementById("filter-check-out").value;
        this.searchGuests = parseInt(document.getElementById("filter-guests").value) || 2;
    },

    updateGuestsLimit() {
        const stdCheckbox = document.getElementById("filter-cat-std");
        const dlxCheckbox = document.getElementById("filter-cat-dlx");
        const steCheckbox = document.getElementById("filter-cat-ste");

        if (!stdCheckbox || !dlxCheckbox || !steCheckbox) return;

        const isStd = stdCheckbox.checked;
        const isDlx = dlxCheckbox.checked;
        const isSte = steCheckbox.checked;
        
        const guestsInput = document.getElementById("filter-guests");
        if (!guestsInput) return;

        let maxLimit = 4; // Default limit

        // Standard-only is max 2. Any other combo/single (Deluxe, Suite, or combos) is max 4.
        if (isStd && !isDlx && !isSte) {
            maxLimit = 2;
        } else {
            maxLimit = 4;
        }

        // Update attribute
        guestsInput.max = maxLimit;

        // Clamp input value if it exceeds new maximum limit
        if (parseInt(guestsInput.value) > maxLimit) {
            guestsInput.value = maxLimit;
            this.syncSearchState();
        }
    },

    bindEvents() {
        // Navigation clicks
        document.querySelectorAll(".nav-item").forEach(item => {
            item.addEventListener("click", (e) => {
                const targetView = e.currentTarget.getAttribute("data-view");
                this.switchView(targetView);
            });
        });

        // Add Category Submit
        const addCategoryForm = document.getElementById("add-category-form");
        if (addCategoryForm) {
            addCategoryForm.addEventListener("submit", async (e) => {
                e.preventDefault();
                const name = document.getElementById("cat-name").value;
                const tariff = parseFloat(document.getElementById("cat-tariff").value);
                const maxOcc = parseInt(document.getElementById("cat-max-occ").value);
                try {
                    await DataState.addCategory(name, tariff, maxOcc);
                    this.showToast("Category created successfully!", "success");
                    addCategoryForm.reset();
                    this.renderAll();
                } catch (err) {
                    this.showToast(err.message, "error");
                }
            });
        }

        // Add Room Submit
        const addRoomForm = document.getElementById("add-room-form");
        if (addRoomForm) {
            addRoomForm.addEventListener("submit", async (e) => {
                e.preventDefault();
                const num = document.getElementById("room-number-input").value;
                const catId = document.getElementById("room-category-select").value;
                const price = document.getElementById("room-price-override").value;
                try {
                    await DataState.addRoom(num, catId, price);
                    this.showToast("Room added successfully!", "success");
                    addRoomForm.reset();
                    this.renderAll();
                } catch (err) {
                    this.showToast(err.message, "error");
                }
            });
        }

        // Horizontal Search Bar submit
        const checkAvailForm = document.getElementById("check-avail-form");
        if (checkAvailForm) {
            checkAvailForm.addEventListener("submit", (e) => {
                e.preventDefault();
                this.syncSearchState();
                
                try {
                    BookingValidator.validate("Test", DataState.rooms[0], DataState.categories[0], this.searchCheckIn, this.searchCheckOut, this.searchGuests, []);
                    this.renderAvailableRoomsGrid();
                    this.showToast(`Search completed. Showing vacancies for ${this.searchCheckIn} to ${this.searchCheckOut}`, "success");
                } catch (err) {
                    this.showToast(err.message, "error");
                }
            });
        }

        // Side Filters Checkboxes
        document.querySelectorAll(".sidebar-checkbox-filter").forEach(cb => {
            cb.addEventListener("change", () => {
                this.updateGuestsLimit();
                this.renderAvailableRoomsGrid();
            });
        });

        // Live Clamping of Guests Input
        const guestsInput = document.getElementById("filter-guests");
        if (guestsInput) {
            guestsInput.addEventListener("input", () => {
                this.updateGuestsLimit();
            });
        }

        // Sign Up submission
        const signupForm = document.getElementById("customer-signup-form");
        if (signupForm) {
            signupForm.addEventListener("submit", async (e) => {
                e.preventDefault();
                const name = document.getElementById("signup-guest-name").value.trim();
                const email = document.getElementById("signup-email").value.trim();
                const user = document.getElementById("signup-username").value.trim();
                const pass = document.getElementById("signup-password").value.trim();

                // Email Validation (Client-Side)
                const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
                if (!emailRegex.test(email)) {
                    this.showToast("Please enter a valid email address.", "error");
                    return;
                }

                try {
                    await DataState.registerAccount(name, user, pass, email);
                    this.showToast("Account registered! Please sign in below.", "success");
                    signupForm.reset();
                    this.toggleLoginTab("signin");
                } catch (err) {
                    this.showToast(err.message, "error");
                }
            });
        }

        // Sign In submission
        const signinForm = document.getElementById("customer-login-form");
        if (signinForm) {
            signinForm.addEventListener("submit", async (e) => {
                e.preventDefault();
                const user = document.getElementById("login-username").value.trim();
                const pass = document.getElementById("login-password").value.trim();

                try {
                    const acct = await DataState.authenticate(user, pass);
                    DataState.currentUser = { 
                        role: "customer", 
                        name: acct.fullName, 
                        username: acct.username, 
                        email: acct.email || "No email registered" 
                    };
                    DataState.save();
                    this.showApp(DataState.currentUser);
                    this.showToast(`Welcome back, ${acct.fullName}!`, "success");
                } catch (err) {
                    this.showToast(err.message, "error");
                }
            });
        }

        // Staff login submission
        const adminLoginForm = document.getElementById("admin-login-form");
        if (adminLoginForm) {
            adminLoginForm.addEventListener("submit", (e) => {
                e.preventDefault();
                const user = document.getElementById("login-admin-user").value.trim();
                const pass = document.getElementById("login-admin-pass").value.trim();

                if (user.toLowerCase() === "admin" && pass === "admin") {
                    DataState.currentUser = { role: "admin", name: "Administrator" };
                    DataState.save();
                    this.showApp(DataState.currentUser);
                    this.showToast("Authorized Staff Session Opened.", "success");
                } else {
                    this.showToast("Access Denied! Invalid credentials.", "error");
                }
            });
        }

        // Final Confirm Booking Submission inside Modal
        const finalBookingForm = document.getElementById("modal-booking-form");
        if (finalBookingForm) {
            finalBookingForm.addEventListener("submit", async (e) => {
                e.preventDefault();
                if (!this.selectedRoomToBook) return;

                const guestName = document.getElementById("modal-guest-name").value;
                const roomNum = this.selectedRoomToBook.roomNumber;
                const checkIn = this.searchCheckIn;
                const checkOut = this.searchCheckOut;
                const guests = this.searchGuests;

                try {
                    const b = await DataState.createBooking(guestName, roomNum, checkIn, checkOut, guests);
                    this.showToast(`Booking ${b.id} confirmed! Grand Total: ₹${b.totalTariff}`, "success");
                    this.closeBookingModal();
                    this.renderAll();
                } catch (err) {
                    this.showToast(err.message, "error");
                }
            });
        }
    },

    toggleLoginTab(role) {
        DataState.loginRoleMode = role;
        
        document.getElementById("tab-signin").classList.remove("active");
        document.getElementById("tab-signup").classList.remove("active");
        document.getElementById("tab-admin").classList.remove("active");
        
        document.getElementById("customer-login-form").style.display = "none";
        document.getElementById("customer-signup-form").style.display = "none";
        document.getElementById("admin-login-form").style.display = "none";

        if (role === "signin") {
            document.getElementById("tab-signin").classList.add("active");
            document.getElementById("customer-login-form").style.display = "block";
        } else if (role === "signup") {
            document.getElementById("tab-signup").classList.add("active");
            document.getElementById("customer-signup-form").style.display = "block";
        } else {
            document.getElementById("tab-admin").classList.add("active");
            document.getElementById("admin-login-form").style.display = "block";
        }
    },

    showApp(user) {
        document.getElementById("sidebar-user-name").innerText = user.name;
        document.getElementById("sidebar-avatar").innerText = user.name.charAt(0).toUpperCase();

        const navDash = document.getElementById("nav-dashboard");
        const navRooms = document.getElementById("nav-rooms");
        const navBooking = document.getElementById("nav-booking");
        const navReports = document.getElementById("nav-reports");
        const navAccount = document.getElementById("nav-account");

        if (user.role === "admin") {
            document.getElementById("sidebar-user-role").innerText = "Staff Account";
            
            navDash.classList.remove("hidden");
            navRooms.classList.remove("hidden");
            navReports.classList.remove("hidden");
            if (navAccount) navAccount.classList.add("hidden");
            document.getElementById("sidebar-support-info").style.display = "none";
            
            this.switchView("dashboard");
        } else {
            document.getElementById("sidebar-user-role").innerText = "Customer Account";
            
            navDash.classList.add("hidden");
            navRooms.classList.add("hidden");
            navReports.classList.add("hidden");
            if (navAccount) navAccount.classList.remove("hidden");
            document.getElementById("sidebar-support-info").style.display = "block";

            this.switchView("booking");
        }

        document.getElementById("login-portal").classList.add("hidden");
        document.getElementById("app-container").classList.remove("hidden");
    },

    logout() {
        DataState.currentUser = null;
        DataState.save();

        document.getElementById("customer-login-form").reset();
        document.getElementById("customer-signup-form").reset();
        document.getElementById("admin-login-form").reset();

        document.getElementById("app-container").classList.add("hidden");
        document.getElementById("login-portal").classList.remove("hidden");
        
        this.showToast("Logged out successfully.", "success");
    },

    switchView(viewId) {
        document.querySelectorAll(".nav-item").forEach(item => item.classList.remove("active"));
        document.querySelectorAll(".view-section").forEach(sec => sec.style.display = "none");

        const targetNav = document.querySelector(`.nav-item[data-view="${viewId}"]`);
        if (targetNav) targetNav.classList.add("active");

        const targetSec = document.getElementById(`${viewId}-view`);
        if (targetSec) targetSec.style.display = "block";

        window.scrollTo(0,0);
    },

    renderAll() {
        this.renderStats();
        this.renderCategorySelects();
        this.renderAdminCategoriesTable();
        this.renderAdminRoomsGrid();
        this.renderAvailableRoomsGrid();
        this.renderBookingsTable();
        this.renderCustomerBookingsTable();
        this.renderReports();
    },

    renderStats() {
        const totalRooms = DataState.rooms.length;
        const activeBookings = DataState.bookings.filter(b => b.status === "ACTIVE").length;
        const totalRevenue = DataState.bookings
            .filter(b => b.status === "ACTIVE")
            .reduce((sum, b) => sum + b.totalTariff, 0);
            
        const today = new Date().toISOString().split('T')[0];
        const occupiedToday = DataState.bookings.filter(b => b.status === "ACTIVE" && b.checkIn <= today && b.checkOut > today).length;

        document.getElementById("stat-total-rooms").innerText = totalRooms;
        document.getElementById("stat-active-bkgs").innerText = activeBookings;
        document.getElementById("stat-revenue").innerText = "₹" + totalRevenue.toLocaleString('en-IN', { maximumFractionDigits: 0 });
        document.getElementById("stat-occupied").innerText = occupiedToday;
    },

    renderCategorySelects() {
        const selectEl = document.getElementById("room-category-select");
        if (!selectEl) return;
        selectEl.innerHTML = "";
        DataState.categories.forEach(c => {
            const opt = document.createElement("option");
            opt.value = c.id;
            opt.innerText = `${c.name} (Max Occupants: ${c.maxOccupancy})`;
            selectEl.appendChild(opt);
        });
    },

    renderAdminCategoriesTable() {
        const tbody = document.getElementById("admin-categories-tbody");
        if (!tbody) return;
        tbody.innerHTML = "";

        if (DataState.categories.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-muted" style="text-align: center;">No categories available.</td></tr>';
            return;
        }

        DataState.categories.forEach(c => {
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td class="font-bold text-cyan">${c.id}</td>
                <td>${c.name}</td>
                <td>₹${c.baseTariff.toFixed(2)}</td>
                <td>${c.maxOccupancy} occupants</td>
                <td>
                    <button class="btn btn-danger btn-sm" onclick="UI.handleDeleteCategory('${c.id}')">Delete</button>
                </td>
            `;
            tbody.appendChild(tr);
        });
    },

    renderAdminRoomsGrid() {
        const grid = document.getElementById("admin-rooms-grid");
        if (!grid) return;
        grid.innerHTML = "";

        if (DataState.rooms.length === 0) {
            grid.innerHTML = '<div class="text-muted" style="grid-column: 1/-1; text-align: center; padding: 40px;">No rooms found in system.</div>';
            return;
        }

        const today = new Date().toISOString().split('T')[0];

        DataState.rooms.forEach(r => {
            const cat = DataState.categories.find(c => c.id === r.categoryId) || { name: 'Unknown', baseTariff: 0 };
            const price = r.basePrice !== null ? r.basePrice : cat.baseTariff;

            // Determine occupancy status for Today
            const isOccupiedToday = DataState.bookings.some(b => b.roomNumber === r.roomNumber && b.status === "ACTIVE" && b.checkIn <= today && b.checkOut > today);
            
            let statusText = "Operational";
            let statusClass = "active";
            if (!r.isAvailable) {
                statusText = "Maintenance";
                statusClass = "maintenance";
            } else if (isOccupiedToday) {
                statusText = "Occupied Today";
                statusClass = "maintenance"; // reuse red glow or create blue
            } else {
                statusText = "Vacant / Free";
                statusClass = "active";
            }

            // Create appropriate badge style
            let badgeHtml = `<span class="status-pill ${isOccupiedToday ? 'cancelled-booking' : (r.isAvailable ? 'active-booking' : 'cancelled-booking')}" style="font-size:0.7rem;">
                ${statusText}
            </span>`;
            
            const card = document.createElement("div");
            card.className = "room-card";
            card.innerHTML = `
                <div class="room-card-header">
                    <div class="room-number">Room ${r.roomNumber}</div>
                    <span class="category-badge ${cat.name.toLowerCase()}">${cat.name}</span>
                </div>
                <div class="room-details">
                    <div>
                        <span>Price per Night:</span>
                        <span class="room-price-tag">₹${price.toFixed(0)}</span>
                    </div>
                    <div>
                        <span>Status:</span>
                        <div class="room-status-indicator">
                            ${badgeHtml}
                        </div>
                    </div>
                </div>
                <div class="room-card-actions">
                    <button class="btn btn-secondary btn-sm" onclick="UI.toggleRoomStatus('${r.roomNumber}')">Toggle Status</button>
                    <button class="btn btn-danger btn-sm" onclick="UI.handleDeleteRoom('${r.roomNumber}')">Delete</button>
                </div>
            `;
            grid.appendChild(card);
        });
    },

    renderAvailableRoomsGrid() {
        const grid = document.getElementById("available-rooms-grid");
        if (!grid) return;
        grid.innerHTML = "";

        const activeCats = [];
        if (document.getElementById("filter-cat-std") && document.getElementById("filter-cat-std").checked) activeCats.push("CAT-001");
        if (document.getElementById("filter-cat-dlx") && document.getElementById("filter-cat-dlx").checked) activeCats.push("CAT-002");
        if (document.getElementById("filter-cat-ste") && document.getElementById("filter-cat-ste").checked) activeCats.push("CAT-003");

        const filterMaxPrice = parseFloat(document.getElementById("filter-price").value) || Infinity;

        let filteredRooms = [...DataState.rooms]; // We show ALL operational rooms, but tag booked ones

        // Category filter
        if (activeCats.length > 0) {
            filteredRooms = filteredRooms.filter(r => activeCats.includes(r.categoryId));
        }

        // Apply price cap
        filteredRooms = filteredRooms.filter(r => {
            const cat = DataState.categories.find(c => c.id === r.categoryId) || { baseTariff: 0 };
            const price = r.basePrice !== null ? r.basePrice : cat.baseTariff;
            return price <= filterMaxPrice;
        });

        if (filteredRooms.length === 0) {
            grid.innerHTML = `<div class="text-muted" style="text-align: center; padding: 50px; grid-column: 1/-1; background: #fff; border: 1px solid var(--card-border); border-radius: 12px; width: 100%;">
                ❌ No vacant rooms match your filters. Try adjusting the side selectors.
            </div>`;
            return;
        }

        filteredRooms.forEach(r => {
            const cat = DataState.categories.find(c => c.id === r.categoryId) || { name: 'Unknown', baseTariff: 0, maxOccupancy: 2 };
            const price = r.basePrice !== null ? r.basePrice : cat.baseTariff;
            const imgPath = DataState.imagesMap[r.categoryId] || "room_standard.jpg";

            // Check if room is booked for the queried dates
            let isBooked = false;
            if (this.searchCheckIn && this.searchCheckOut) {
                isBooked = DataState.bookings.some(b => {
                    if (b.roomNumber === r.roomNumber && b.status === "ACTIVE") {
                        const bIn = new Date(b.checkIn);
                        const bOut = new Date(b.checkOut);
                        const qIn = new Date(this.searchCheckIn);
                        const qOut = new Date(this.searchCheckOut);
                        return bIn < qOut && bOut > qIn;
                    }
                    return false;
                });
            }

            // Also check general maintenance availability
            const isAvailableForBooking = r.isAvailable && !isBooked;

            let quoteHtml = "";
            let btnHtml = "";
            
            if (this.searchCheckIn && this.searchCheckOut) {
                const q = TariffCalculator.calculate(r, cat, this.searchCheckIn, this.searchCheckOut, this.searchGuests);
                
                if (isBooked) {
                    quoteHtml = `
                        <div class="quote-card" style="background:#fff5f5; border-color:#ffeedd;">
                            <div class="text-red font-bold" style="display:flex; align-items:center; gap:5px; font-size:0.78rem;">
                                <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect><line x1="16" y1="2" x2="16" y2="6"></line><line x1="8" y1="2" x2="8" y2="6"></line><line x1="3" y1="10" x2="21" y2="10"></line></svg>
                                Occupied for your dates
                            </div>
                            <div style="font-size:0.75rem; color:var(--text-secondary); margin-top:4px;">Try searching other dates or select another room.</div>
                        </div>
                    `;
                    btnHtml = `<button class="btn btn-secondary btn-sm" style="width: 100%; cursor: not-allowed; background:#e9ecef; border-color:#ced4da; color:#6c757d;" disabled>Sold Out</button>`;
                } else if (!r.isAvailable) {
                    quoteHtml = `
                        <div class="quote-card" style="background:#fff8eb; border-color:#ffe8cc;">
                            <div class="text-yellow font-bold" style="display:flex; align-items:center; gap:5px; font-size:0.78rem;">
                                Maintenance / Out of Service
                            </div>
                        </div>
                    `;
                    btnHtml = `<button class="btn btn-secondary btn-sm" style="width: 100%; cursor: not-allowed; color:#6c757d;" disabled>Unavailable</button>`;
                } else {
                    quoteHtml = `
                        <div class="quote-card">
                            <div class="quote-line"><span>Stay:</span><span>${q.nights} night(s)</span></div>
                            <div class="quote-line"><span>Base Tariff:</span><span>₹${q.baseTotal.toFixed(0)}</span></div>
                            ${q.seasonalCharge > 0 ? `<div class="quote-line"><span>Peak/Weekend Surcharge:</span><span>+₹${q.seasonalCharge.toFixed(0)}</span></div>` : ''}
                            ${q.extraGuestCharge > 0 ? `<div class="quote-line"><span>Extra Guest Surcharge:</span><span>+₹${q.extraGuestCharge.toFixed(0)}</span></div>` : ''}
                            <div class="quote-total"><span>Grand Total:</span><span>₹${q.totalTariff.toFixed(0)}</span></div>
                        </div>
                    `;
                    btnHtml = `<button class="btn btn-primary btn-sm" style="width: 100%; font-size: 0.82rem; background:#008009;" onclick="UI.openBookingModal('${r.roomNumber}')">Book for ₹${q.totalTariff.toFixed(0)}</button>`;
                }
            } else {
                if (!r.isAvailable) {
                    btnHtml = `<button class="btn btn-secondary btn-sm" style="width: 100%; cursor: not-allowed;" disabled>Maintenance</button>`;
                } else {
                    btnHtml = `<button class="btn btn-primary btn-sm" style="width: 100%; font-size: 0.82rem;" onclick="UI.openBookingModal('${r.roomNumber}')">Book Room</button>`;
                }
            }

            // Booked badge display inside the visual card
            let bookedBadge = "";
            if (isBooked) {
                bookedBadge = `<span class="status-pill cancelled-booking" style="position:absolute; top:12px; left:12px; font-size:0.7rem; box-shadow:0 2px 6px rgba(0,0,0,0.2);">OCCUPIED</span>`;
            } else if (!r.isAvailable) {
                bookedBadge = `<span class="status-pill cancelled-booking" style="position:absolute; top:12px; left:12px; font-size:0.7rem; background:#ffc107; color:#000; box-shadow:0 2px 6px rgba(0,0,0,0.2);">MAINTENANCE</span>`;
            } else {
                bookedBadge = `<span class="status-pill active-booking" style="position:absolute; top:12px; left:12px; font-size:0.7rem; box-shadow:0 2px 6px rgba(0,0,0,0.2);">VACANT</span>`;
            }

            const card = document.createElement("div");
            card.className = "horizontal-room-card";
            card.style.opacity = isAvailableForBooking ? "1" : "0.75";
            card.innerHTML = `
                <div class="room-image-left" style="background-image: url('${imgPath}')">
                    ${bookedBadge}
                </div>
                <div class="room-details-mid">
                    <div class="room-title-row">
                        <div>
                            <h3>${cat.name} Room ${r.roomNumber}</h3>
                            <div style="font-size:0.75rem; color:var(--text-secondary); margin-top:2px;">Nexoria Grand Luxury Collection</div>
                            <div class="room-rating-stars" style="color: #ffb700; font-size: 0.8rem; margin-top: 4px; display: flex; align-items: center; gap: 4px;">
                                <span>${'★'.repeat(Math.round(r.rating || 4.0))}${'☆'.repeat(5 - Math.round(r.rating || 4.0))}</span>
                                <span style="color: var(--text-secondary); font-size: 0.72rem; font-weight: 500;">
                                    (${(r.rating || 4.0).toFixed(1)} / 5.0 Rating)
                                </span>
                            </div>
                        </div>
                        <span class="category-badge ${cat.name.toLowerCase()}">${cat.name}</span>
                    </div>
                    <div class="room-features-badges">
                        <span class="feature-tag highlight">Free Cancellation</span>
                        <span class="feature-tag highlight">Free High-Speed WiFi</span>
                        <span class="feature-tag">Air Conditioning</span>
                        <span class="feature-tag">Minibar</span>
                        <span class="feature-tag">Balcony Access</span>
                    </div>
                    <p class="room-desc-text">
                        A beautiful hotel room offering premium bedding, elegant desk furniture, smart TV, coffee machine, and luxury bath supplies. 
                        Perfect for ${cat.maxOccupancy} guests.
                    </p>
                    ${quoteHtml}
                </div>
                <div class="room-actions-right">
                    <div class="review-badge-container">
                        <div class="review-text">
                            <div class="review-label">${isBooked ? 'Popular' : 'Superb'}</div>
                            <div class="review-count">24 reviews</div>
                        </div>
                        <div class="review-score">${isBooked ? '8.9' : '9.2'}</div>
                    </div>
                    
                    <div class="pricing-block">
                        <span class="price-sub">per night</span>
                        <span class="price">₹${price.toFixed(0)}</span>
                    </div>

                    ${btnHtml}
                </div>
            `;
            grid.appendChild(card);
        });
    },

    openBookingModal(roomNum) {
        const room = DataState.rooms.find(r => r.roomNumber === roomNum);
        if (!room) return;
        
        this.selectedRoomToBook = room;
        const cat = DataState.categories.find(c => c.id === room.categoryId);

        // Prepopulate text inputs
        document.getElementById("modal-room-number").innerText = roomNum;
        document.getElementById("modal-room-category").innerText = cat.name;
        document.getElementById("modal-check-in").innerText = this.searchCheckIn;
        document.getElementById("modal-check-out").innerText = this.searchCheckOut;
        document.getElementById("modal-guests-count").innerText = this.searchGuests;

        // Populate dynamic price breakdown
        const q = TariffCalculator.calculate(room, cat, this.searchCheckIn, this.searchCheckOut, this.searchGuests);
        document.getElementById("m-nights").innerText = `${q.nights} night(s)`;
        document.getElementById("m-base-total").innerText = `₹${q.baseTotal.toFixed(2)}`;
        document.getElementById("m-seasonal").innerText = `₹${q.seasonalCharge.toFixed(2)}`;
        document.getElementById("m-extra").innerText = `₹${q.extraGuestCharge.toFixed(2)}`;
        document.getElementById("m-total").innerText = `₹${q.totalTariff.toFixed(2)}`;

        // Guest name handling
        const nameField = document.getElementById("modal-guest-name");
        if (DataState.currentUser) {
            nameField.value = DataState.currentUser.name;
            if (DataState.currentUser.role === "customer") {
                nameField.setAttribute("readonly", true);
            } else {
                nameField.removeAttribute("readonly");
            }
        }

        document.getElementById("booking-modal").classList.add("active");
    },

    closeBookingModal() {
        document.getElementById("booking-modal").classList.remove("active");
        this.selectedRoomToBook = null;
    },

    renderBookingsTable() {
        const tbody = document.getElementById("bookings-tbody");
        if (!tbody) return;
        tbody.innerHTML = "";

        let filteredBkgs = [...DataState.bookings];
        if (DataState.currentUser && DataState.currentUser.role === "customer") {
            filteredBkgs = filteredBkgs.filter(b => b.guestName.toLowerCase() === DataState.currentUser.name.toLowerCase());
        }

        if (filteredBkgs.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-muted" style="text-align: center;">No bookings found.</td></tr>';
            return;
        }

        filteredBkgs.reverse().forEach(b => {
            const tr = document.createElement("tr");
            const statusClass = b.status === "ACTIVE" ? "active-booking" : "cancelled-booking";
            
            tr.innerHTML = `
                <td class="font-bold text-cyan">${b.id}</td>
                <td>${b.guestName}</td>
                <td>Room ${b.roomNumber}</td>
                <td>${b.checkIn} to ${b.checkOut}</td>
                <td>${b.numberOfGuests}</td>
                <td class="font-bold text-green">₹${b.totalTariff.toFixed(2)}</td>
                <td>
                    <span class="status-pill ${statusClass}">${b.status}</span>
                </td>
                <td>
                    ${b.status === "ACTIVE" ? `<button class="btn btn-danger btn-sm" onclick="UI.handleCancelBooking('${b.id}')">Cancel</button>` : `<span class="text-muted">-</span>`}
                </td>
            `;
            tbody.appendChild(tr);
        });
    },

    renderCustomerBookingsTable() {
        const tbody = document.getElementById("customer-bookings-tbody");
        const panel = document.getElementById("customer-bookings-panel");
        if (!tbody || !panel) return;

        if (!DataState.currentUser || DataState.currentUser.role !== "customer") {
            panel.style.display = "none";
            return;
        }

        panel.style.display = "block";
        tbody.innerHTML = "";

        // Populate profile info inside Account View
        const profileName = document.getElementById("account-profile-name");
        const profileUser = document.getElementById("account-profile-username");
        const profileEmail = document.getElementById("account-profile-email");

        if (profileName) profileName.innerText = DataState.currentUser.name || "--";
        if (profileUser) profileUser.innerText = DataState.currentUser.username || "john";
        if (profileEmail) profileEmail.innerText = DataState.currentUser.email || "john.doe@gmail.com";

        const myName = DataState.currentUser.name || "";
        const myBookings = DataState.bookings.filter(b => b.guestName.toLowerCase() === myName.toLowerCase());

        if (myBookings.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-muted" style="text-align: center;">You have no reservations.</td></tr>';
            return;
        }

        myBookings.reverse().forEach(b => {
            const tr = document.createElement("tr");
            const statusClass = b.status === "ACTIVE" ? "active-booking" : "cancelled-booking";
            const canCancel = b.status === "ACTIVE";

            // Find room category to display room type
            const room = DataState.rooms.find(r => r.roomNumber === b.roomNumber);
            const roomType = room ? room.categoryName : "Room";

            tr.innerHTML = `
                <td class="font-bold text-cyan">${b.id}</td>
                <td>
                    <div class="font-bold">${roomType} Room ${b.roomNumber}</div>
                </td>
                <td>${b.checkIn}</td>
                <td>${b.checkOut}</td>
                <td>${b.numberOfGuests} occupant(s)</td>
                <td class="font-bold text-green">₹${b.totalTariff.toFixed(0)}</td>
                <td><span class="status-pill ${statusClass}">${b.status}</span></td>
                <td>
                    ${canCancel ? `
                        <button class="btn btn-danger btn-sm" style="padding:4px 10px;" onclick="UI.handleCancelBooking('${b.id}')">
                            Cancel
                        </button>
                    ` : '<span class="text-muted" style="font-size:0.8rem">-</span>'}
                </td>
            `;
            tbody.appendChild(tr);
        });
    },

    renderReports() {
        // Daily Activity
        const reportDateInput = document.getElementById("report-daily-date");
        let date = reportDateInput ? reportDateInput.value : '';
        if (!date) {
            date = new Date().toISOString().split('T')[0];
            if (reportDateInput) reportDateInput.value = date;
        }

        const checkIns = DataState.bookings.filter(b => b.checkIn === date && b.status === "ACTIVE");
        const checkOuts = DataState.bookings.filter(b => b.checkOut === date && b.status === "ACTIVE");

        const checkinList = document.getElementById("report-checkins-list");
        const checkoutList = document.getElementById("report-checkouts-list");

        if (checkinList) {
            checkinList.innerHTML = checkIns.length === 0 ? '<div class="text-muted">No scheduled check-ins today.</div>' : '';
            checkIns.forEach(b => {
                checkinList.innerHTML += `<div class="user-badge" style="margin-bottom: 10px; justify-content: space-between;">
                    <div>
                        <div class="font-bold">${b.guestName}</div>
                        <div class="text-muted" style="font-size:0.75rem">Booking: ${b.id} | Room ${b.roomNumber}</div>
                    </div>
                    <span class="font-bold text-green">₹${b.totalTariff.toFixed(0)}</span>
                </div>`;
            });
        }

        if (checkoutList) {
            checkoutList.innerHTML = checkOuts.length === 0 ? '<div class="text-muted">No scheduled check-outs today.</div>' : '';
            checkOuts.forEach(b => {
                checkoutList.innerHTML += `<div class="user-badge" style="margin-bottom: 10px; justify-content: space-between;">
                    <div>
                        <div class="font-bold">${b.guestName}</div>
                        <div class="text-muted" style="font-size:0.75rem">Booking: ${b.id} | Room ${b.roomNumber}</div>
                    </div>
                    <span class="font-bold text-green">₹${b.totalTariff.toFixed(0)}</span>
                </div>`;
            });
        }

        // Financials
        const realizedRev = DataState.bookings.filter(b => b.status === "ACTIVE").reduce((sum, b) => sum + b.totalTariff, 0);
        const lostRev = DataState.bookings.filter(b => b.status === "CANCELLED").reduce((sum, b) => sum + b.totalTariff, 0);
        
        const activeCount = DataState.bookings.filter(b => b.status === "ACTIVE").length;
        const cancelledCount = DataState.bookings.filter(b => b.status === "CANCELLED").length;

        if (document.getElementById("report-realized-rev")) {
            document.getElementById("report-realized-rev").innerText = "₹" + realizedRev.toLocaleString('en-IN');
            document.getElementById("report-lost-rev").innerText = "₹" + lostRev.toLocaleString('en-IN');
            document.getElementById("report-active-count").innerText = activeCount;
            document.getElementById("report-cancelled-count").innerText = cancelledCount;
        }
    },

    async handleDeleteCategory(id) {
        if (confirm("Are you sure you want to delete this category?")) {
            try {
                await DataState.deleteCategory(id);
                this.showToast("Category deleted.", "success");
                this.renderAll();
            } catch (err) {
                this.showToast(err.message, "error");
            }
        }
    },

    async handleDeleteRoom(num) {
        if (confirm(`Are you sure you want to delete Room ${num}?`)) {
            try {
                await DataState.deleteRoom(num);
                this.showToast(`Room ${num} deleted.`, "success");
                this.renderAll();
            } catch (err) {
                this.showToast(err.message, "error");
            }
        }
    },

    async toggleRoomStatus(num) {
        try {
            const room = DataState.rooms.find(r => r.roomNumber === num);
            if (!room) return;
            await DataState.updateRoom(num, room.categoryId, room.basePrice !== null ? room.basePrice : "", !room.isAvailable);
            this.showToast(`Room ${num} status toggled.`, "success");
            this.renderAll();
        } catch (err) {
            this.showToast(err.message, "error");
        }
    },

    async handleCancelBooking(id) {
        if (confirm(`Are you sure you want to cancel booking ${id}?`)) {
            try {
                await DataState.cancelBooking(id);
                this.showToast(`Booking ${id} has been cancelled. Room is freed.`, "success");
                this.renderAll();
            } catch (err) {
                this.showToast(err.message, "error");
            }
        }
    },

    // Toast notifications
    showToast(message, type = "success") {
        const container = document.getElementById("toast-container");
        if (!container) return;

        const toast = document.createElement("div");
        toast.className = `toast ${type}`;
        toast.innerHTML = `
            <span>${message}</span>
        `;
        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateY(-10px)';
            setTimeout(() => toast.remove(), 300);
        }, 4000);
    }
};

// Initialize UI
window.addEventListener("DOMContentLoaded", () => {
    UI.init();
});
