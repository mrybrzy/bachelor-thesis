import React, { useEffect, useState } from 'react';

function App() {
    const [message, setMessage] = useState("");
    const [username, setUsername] = useState("john_doe"); // Set default username here

    useEffect(() => {
        if (username) {
            fetch(`http://localhost:8080/user/${username}`)
                .then((response) => response.text())
                .then((data) => setMessage(data))
                .catch((error) => console.error("Error:", error));
        }
    }, [username]); // Re-run the effect when the username changes

    return (
        <div className="App">
            <h1>{message}</h1>
            {/* Optionally, allow the user to change the username */}
            <input
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="Enter username"
            />
        </div>
    );
}

export default App;
