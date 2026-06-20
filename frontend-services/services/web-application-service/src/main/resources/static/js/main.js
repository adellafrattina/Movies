function selectMovie(movie) {
	alert("You selected: " + movie);
}

function renderMovies(movies) {
	const results = document.getElementById("results");

	if (!movies || movies.length === 0) {
		results.innerHTML = "<p>No movies found</p>";
		return;
	}

	results.innerHTML = "";

	const box = document.createElement("div");
	box.className = "movies-box";

	movies.forEach(movie => {
		const item = document.createElement("div");
		item.className = "movie-item";

		item.innerText = movie;

		item.onclick = () => {
			selectMovie(movie);
		};

		box.appendChild(item);
	});

	results.appendChild(box);
}

async function searchMovie() {
	const query = document.getElementById("searchInput").value;
	const results = document.getElementById("results");

	if (!query) {
		results.innerHTML = "<p>Insert a title</p>";
		return;
	}

	try {
		const response = await fetch("/catalog/search", {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify({ query })
		});

		if (!response.ok)
			throw new Error("Error in the request");

		const data = await response.json();

		renderMovies(data);

	} catch (err) {
		console.error(err);
		results.innerHTML = "<p>Error while searching</p>";
	}
}
