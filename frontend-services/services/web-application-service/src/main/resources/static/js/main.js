document.addEventListener("DOMContentLoaded", initHomePage);

function initHomePage() {
	renderAuthArea();
	renderAddMovieButton();
	renderRemoveMovieButton();

	document.getElementById("searchMode").addEventListener("change", clearResults);
}

function renderAuthArea() {
	const authArea = document.getElementById("authArea");
	authArea.innerHTML = "";

	if (isLoggedIn()) {
		const username = getLoggedInUsername();

		const userMenu = document.createElement("div");
		userMenu.className = "user-menu";

		const userBtn = document.createElement("button");
		userBtn.className = "user-btn";
		userBtn.innerText = username;
		userBtn.onclick = (event) => {
			event.stopPropagation();
			toggleUserDropdown();
		};

		const dropdown = document.createElement("div");
		dropdown.id = "userDropdown";
		dropdown.className = "dropdown-menu hidden";

		const logoutBtn = document.createElement("button");
		logoutBtn.innerText = "Logout";
		logoutBtn.onclick = logout;

		dropdown.appendChild(logoutBtn);
		userMenu.appendChild(userBtn);
		userMenu.appendChild(dropdown);
		authArea.appendChild(userMenu);

		document.addEventListener("click", closeUserDropdownOnOutsideClick);
	} else {
		const loginBtn = document.createElement("button");
		loginBtn.className = "login-btn";
		loginBtn.innerText = "Login";
		loginBtn.onclick = () => location.href = "login.html";
		authArea.appendChild(loginBtn);
	}
}

function toggleUserDropdown() {
	const dropdown = document.getElementById("userDropdown");
	dropdown.classList.toggle("hidden");
}

function closeUserDropdownOnOutsideClick(event) {
	const dropdown = document.getElementById("userDropdown");
	const userMenu = document.querySelector(".user-menu");

	if (!dropdown || dropdown.classList.contains("hidden")) return;

	if (userMenu && !userMenu.contains(event.target)) {
		dropdown.classList.add("hidden");
	}
}

function renderAddMovieButton() {
	const addMovieBtn = document.getElementById("addMovieBtn");
	addMovieBtn.style.display = isLoggedIn() ? "flex" : "none";
}

function renderRemoveMovieButton() {
	const removeMovieBtn = document.getElementById("removeMovieBtn");
	removeMovieBtn.style.display = isLoggedIn() ? "flex" : "none";
}

function selectMovie(movie) {
	window.location.href = `movie-details.html?id=${encodeURIComponent(movie.id)}`;
}

function clearResults() {
	document.getElementById("results").innerHTML = "";
}

function renderMovies(movies) {
	const results = document.getElementById("results");

	results.innerHTML = "";

	if (!movies || movies.length === 0) {
		results.innerHTML = "<p>No movies found</p>";
		return;
	}

	const box = document.createElement("div");
	box.className = "movies-box";

	movies.forEach(movie => {
		const item = document.createElement("div");
		item.className = "movie-item";

		item.innerText = movie.name;

		item.onclick = () => {
			selectMovie(movie);
		};

		box.appendChild(item);
	});

	results.appendChild(box);
}

async function searchMovie() {
	const query = document.getElementById("searchInput").value;
	const searchMode = document.getElementById("searchMode").value;
	const results = document.getElementById("results");

	clearResults();

	if (!query) {
		results.innerHTML = "<p>Insert a search value</p>";
		return;
	}

	try {
		const params = new URLSearchParams({
			by: searchMode,
			data: query
		});
		const response = await fetch(`${window.APP_CONFIG.BASE_URL}/catalog/search?${params.toString()}`, {
			method: "GET",
			headers: {
				"Content-Type": "application/json"
			}
		});

		if (!response.ok) {
			renderMovies([]);
			return;
		}

		const data = await response.json();
		renderMovies(data.movies);

	} catch (err) {
		console.error(err);
		results.innerHTML = "<p>Error while searching</p>";
	}
}

async function removeMovie() {
	const id = prompt("Enter the ID of the movie to remove:");

	if (id === null || id.trim() === "") return;

	const numericId = Number(id);

	if (Number.isNaN(numericId)) {
		alert("The ID must be a number");
		return;
	}

	try {
		const response = await fetch(`${window.APP_CONFIG.BASE_URL}/catalog/remove`, {
			method: "DELETE",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify({ id: numericId })
		});

		if (!response.ok)
			throw new Error("Error in the request");

		alert("Movie removed successfully");
	} catch (err) {
		console.error(err);
		alert("Error while removing the movie");
	}
}
