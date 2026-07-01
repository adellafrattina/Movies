const LOGGED_USER_KEY = "loggedInUsername";

function getLoggedInUsername() {
	return localStorage.getItem(LOGGED_USER_KEY);
}

function setLoggedInUsername(username) {
	localStorage.setItem(LOGGED_USER_KEY, username);
}

function isLoggedIn() {
	return !!getLoggedInUsername();
}

function logout() {
	localStorage.removeItem(LOGGED_USER_KEY);
	window.location.href = "index.html";
}

async function login() {
	try {
		const username = document.getElementById("loginUsername").value;
		const password = document.getElementById("loginPassword").value;

		const res = await fetch(`${window.APP_CONFIG.BASE_URL}/auth/login`, {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify({ username, password })
		});

		if (res.ok) {
			const data = await res.json();
			setLoggedInUsername(data.username);
			alert("You logged in successfully as " + data.username);
			window.location.href = "index.html";
		} else {
			alert("Failed to login");
		}
	} catch (e) {
		console.error("Exception inside login method: ", e);
		alert("An error occurred during the login procedure");
	}
}

async function register() {
	try {
		const username = document.getElementById("regUsername").value;
		const email = document.getElementById("regEmail").value;
		const password = document.getElementById("regPassword").value;

		const res = await fetch(`${window.APP_CONFIG.BASE_URL}/auth/register`, {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify({ username, email, password })
		});

		if (res.ok) {
			alert("Registration was successful");
			window.location.href = "login.html";
		} else {
			alert("Failed to register");
		}
	} catch (e) {
		console.error("Exception inside register method: ", e);
		alert("An error occurred during the registration procedure");
	}
}
