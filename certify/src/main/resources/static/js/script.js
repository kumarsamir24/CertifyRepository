/* =========================================================
   CERTIFY PORTAL - SHARED JAVASCRIPT
   Written with standard functions (no lambda/arrow functions)
   so it is easy for students to read and explain.
   ========================================================= */

/* 1. Run when page finishes loading */
window.onload = function () {
    loadSavedTheme();
};

/* 2. Dark / Light Theme Toggle */
function toggleTheme() {
    var body = document.body;
    var themeBtn = document.getElementById("themeToggleBtn");

    body.classList.toggle("dark-theme");

    if (body.classList.contains("dark-theme")) {
        if (themeBtn) {
            themeBtn.textContent = "☀️ Light Mode";
        }
        localStorage.setItem("certifyTheme", "dark");
    } else {
        if (themeBtn) {
            themeBtn.textContent = "🌙 Dark Mode";
        }
        localStorage.setItem("certifyTheme", "light");
    }
}

function loadSavedTheme() {
    var savedTheme = localStorage.getItem("certifyTheme");
    var themeBtn = document.getElementById("themeToggleBtn");

    if (savedTheme === "dark") {
        document.body.classList.add("dark-theme");
        if (themeBtn) {
            themeBtn.textContent = "☀️ Light Mode";
        }
    } else {
        if (themeBtn) {
            themeBtn.textContent = "🌙 Dark Mode";
        }
    }
}

/* 3. Mobile Navigation Menu */
function toggleMobileMenu() {
    var navLinks = document.getElementById("navLinks");
    if (navLinks) {
        navLinks.classList.toggle("open");
    }
}

/* 4. Live Search Filter for Job Cards */
function filterJobCards() {
    var input = document.getElementById("jobSearchInput");
    var filterText = input.value.toLowerCase();
    var cards = document.getElementsByClassName("job-card-item");

    for (var i = 0; i < cards.length; i++) {
        var cardText = cards[i].textContent.toLowerCase();
        if (cardText.indexOf(filterText) !== -1) {
            cards[i].style.display = "block";
        } else {
            cards[i].style.display = "none";
        }
    }
}

/* 5. Live Search Filter for Candidate Table Rows */
function filterCandidateRows() {
    var input = document.getElementById("candidateSearchInput");
    var filterText = input.value.toLowerCase();
    var rows = document.getElementsByClassName("candidate-row");

    for (var i = 0; i < rows.length; i++) {
        var rowText = rows[i].textContent.toLowerCase();
        if (rowText.indexOf(filterText) !== -1) {
            rows[i].style.display = "";
        } else {
            rows[i].style.display = "none";
        }
    }
}

/* 6. Toast Popup Notification */
function showToast(message) {
    var toast = document.getElementById("toastBox");
    if (!toast) {
        return;
    }
    toast.textContent = message;
    toast.classList.add("show");

    setTimeout(function () {
        toast.classList.remove("show");
    }, 3000);
}


/* =========================================================
   ADDED FEATURES (everything below is new)
   ========================================================= */

/* 7. Run after the page has loaded: show a toast sent by the server, and the welcome pop-up */
window.addEventListener("load", function () {
    var toast = document.getElementById("toastBox");
    if (toast) {
        var okMessage = toast.getAttribute("data-message");
        var errorMessage = toast.getAttribute("data-error");
        if (errorMessage) {
            toast.classList.add("error");
            showToast(errorMessage);
        } else if (okMessage) {
            showToast(okMessage);
        }
    }
    openWelcomeOnce();
    showJobSkills();
    markSkillChips();
});

/* 8. Welcome pop-up (only on the login page, once for each browser tab) */
function openWelcomeOnce() {
    var box = document.getElementById("welcomeModal");
    if (!box) {
        return;
    }
    var seen = null;
    try {
        seen = sessionStorage.getItem("certifyWelcomeSeen");
    } catch (e) {
        seen = null;
    }
    if (!seen) {
        box.classList.add("open");
    }
}

function closeWelcome() {
    var box = document.getElementById("welcomeModal");
    if (box) {
        box.classList.remove("open");
    }
    try {
        sessionStorage.setItem("certifyWelcomeSeen", "yes");
    } catch (e) {
        /* storage blocked: the pop-up will simply show again next time */
    }
}

/* 9. Skill picker: clicking a chip adds or removes that skill in the text box "skills" */
function readSkills() {
    var input = document.getElementById("skills");
    var list = [];
    if (!input) {
        return list;
    }
    var parts = input.value.split(",");
    for (var i = 0; i < parts.length; i++) {
        var skill = parts[i].trim();
        if (skill !== "") {
            list.push(skill);
        }
    }
    return list;
}

function toggleSkillChip(chip) {
    var input = document.getElementById("skills");
    if (!input) {
        return;
    }
    var skill = chip.getAttribute("data-skill");
    var list = readSkills();
    var foundAt = -1;
    for (var i = 0; i < list.length; i++) {
        if (list[i].toLowerCase() === skill.toLowerCase()) {
            foundAt = i;
        }
    }
    if (foundAt >= 0) {
        list.splice(foundAt, 1);
    } else {
        list.push(skill);
    }
    input.value = list.join(", ");
    markSkillChips();
}

function markSkillChips() {
    var chips = document.getElementsByClassName("chip");
    var list = readSkills();
    for (var i = 0; i < chips.length; i++) {
        var skill = chips[i].getAttribute("data-skill");
        var on = false;
        for (var j = 0; j < list.length; j++) {
            if (skill && list[j].toLowerCase() === skill.toLowerCase()) {
                on = true;
            }
        }
        if (on) {
            chips[i].classList.add("on");
        } else {
            chips[i].classList.remove("on");
        }
    }
}

/* 10. Register page: when a job is chosen, show the skills that job asks for as clickable chips */
function showJobSkills() {
    var select = document.getElementById("position");
    var holder = document.getElementById("jobSkillChips");
    if (!select || !holder) {
        return;
    }
    holder.innerHTML = "";
    var option = select.options[select.selectedIndex];
    var text = option ? option.getAttribute("data-skills") : "";
    if (!text) {
        return;
    }
    var skills = text.split(",");
    for (var i = 0; i < skills.length; i++) {
        var button = document.createElement("button");
        button.type = "button";
        button.className = "chip";
        button.textContent = skills[i].trim();
        button.setAttribute("data-skill", skills[i].trim());
        button.onclick = function () {
            toggleSkillChip(this);
        };
        holder.appendChild(button);
    }
    markSkillChips();
}

/* 11. Show / hide a password */
function togglePassword(inputId, link) {
    var input = document.getElementById(inputId);
    if (!input) {
        return;
    }
    if (input.type === "password") {
        input.type = "text";
        link.textContent = "Hide";
    } else {
        input.type = "password";
        link.textContent = "Show";
    }
}

/* 12. Ask before a risky action (delete). Used as: onsubmit="return askFirst('Delete this job?')" */
function askFirst(message) {
    return window.confirm(message);
}
