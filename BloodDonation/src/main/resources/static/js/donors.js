// Donor list: search, paging and cards
let currentPage = 0;
let latestRequest = 0;
let typingTimer;
const container = document.getElementById("userCardContainer");
const prevButton = document.getElementById("prevPage");
const nextButton = document.getElementById("nextPage");

function loadDonors(page) {
    clearTimeout(typingTimer);
    const request = ++latestRequest;
    const params = new URLSearchParams({
        bloodGroup: document.getElementById("bloodGroup").value,
        city: document.getElementById("city").value,
        page: page
    });

    fetch("/api/users/search?" + params)
        .then(response => {
            // An expired session redirects to the login page
            if (response.redirected) {
                window.location.href = "/login";
                return null;
            }
            if (!response.ok) throw new Error("Search failed: " + response.status);
            return response.json();
        })
        .then(result => {
            if (!result || request !== latestRequest) return; // ignore out-of-date replies
            currentPage = result.page;
            container.replaceChildren(...result.donors.map(donorCard));
            if (result.donors.length === 0) showMessage("No donors found.");
            prevButton.disabled = currentPage === 0;
            nextButton.disabled = currentPage + 1 >= result.totalPages;
        })
        .catch(() => {
            if (request !== latestRequest) return;
            showMessage("Could not load donors. Please try again.");
            prevButton.disabled = nextButton.disabled = true;
        });
}

function showMessage(text) {
    const message = document.createElement("p");
    message.textContent = text;
    container.replaceChildren(message);
}

// Uses textContent so donor-supplied values are never treated as HTML
function donorCard(donor) {
    const card = document.createElement("div");
    card.className = "user-card";
    const name = document.createElement("h4");
    name.textContent = donor.userName;
    card.append(name);
    for (const [label, value] of [["Age", donor.age], ["City", donor.city], ["Phone", donor.phone], ["Blood Group", donor.bloodGroup]]) {
        const line = document.createElement("p");
        const strong = document.createElement("strong");
        strong.textContent = label + ":";
        line.append(strong, " " + (value ?? ""));
        card.append(line);
    }
    return card;
}

prevButton.addEventListener("click", () => loadDonors(currentPage - 1));
nextButton.addEventListener("click", () => loadDonors(currentPage + 1));
document.getElementById("bloodGroup").addEventListener("change", () => loadDonors(0));
document.getElementById("city").addEventListener("input", () => {
    clearTimeout(typingTimer);
    typingTimer = setTimeout(() => loadDonors(0), 300);
});
loadDonors(0);
