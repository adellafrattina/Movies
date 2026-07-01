async function addMovie() {
	const id = document.getElementById("movieId").value;
	const name = document.getElementById("movieName").value;
	const year = document.getElementById("movieYear").value;
	const director = document.getElementById("movieDirector").value;
	const genre = document.getElementById("movieGenre").value;

	if (!id || !name || !year || !director || !genre) {
		alert("Please fill in all fields");
		return;
	}

	try {
		const response = await fetch(`${window.APP_CONFIG.BASE_URL}/catalog/add`, {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify({
				id: Number(id),
				name,
				year: Number(year),
				director,
				genre
			})
		});

		if (!response.ok)
			throw new Error("Error in the request");

		alert("Movie added successfully");
		window.location.href = "index.html";
	} catch (err) {
		console.error(err);
		alert("Error while adding the movie");
	}
}
