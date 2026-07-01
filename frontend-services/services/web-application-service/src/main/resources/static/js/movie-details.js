document.addEventListener("DOMContentLoaded", loadMovieDetails);

function getMovieIdFromUrl() {
	const params = new URLSearchParams(window.location.search);
	return params.get("id");
}

async function loadMovieDetails() {
	const container = document.getElementById("movieDetails");
	const id = getMovieIdFromUrl();

	if (!id) {
		container.innerHTML = "<p>No movie ID provided</p>";
		return;
	}

	try {
		const params = new URLSearchParams({
			by: "id",
			data: id
		});
		const response = await fetch(`${window.APP_CONFIG.BASE_URL}/catalog/search?${params.toString()}`, {
			method: "GET",
			headers: {
				"Content-Type": "application/json"
			}
		});

		if (!response.ok)
			throw new Error("Error in the request");

		const data = await response.json();
		const movie = Array.isArray(data.movies) ? data.movies[0] : data.movies;

		renderMovieDetails(movie);
	} catch (err) {
		console.error(err);
		container.innerHTML = "<p>Error while loading movie details</p>";
	}
}

function renderMovieDetails(movie) {
	const container = document.getElementById("movieDetails");

	if (!movie) {
		container.innerHTML = "<p>Movie not found</p>";
		return;
	}

	container.innerHTML = `
		<h2>${movie.name}</h2>
		<p><strong>Id:</strong> ${movie.id}</p>
		<p><strong>Year:</strong> ${movie.year}</p>
		<p><strong>Director:</strong> ${movie.director}</p>
		<p><strong>Genre:</strong> ${movie.genre}</p>
	`;
}
