import React, { useState, useEffect } from "react";
import JWTDecoder from "./JWTDecoder";

const App = () => {
    const [token, setToken] = useState(null);

    useEffect(() => {
        // Example: Fetch token from local storage
        const storedToken = localStorage.getItem("token");
        setToken(storedToken);
    }, []);
    const handleLogout = () => {
        localStorage.removeItem("token"); // Clear token
        setToken(null); // Reset state
        window.location.href = "/login"; // Redirect to login page
    };
    return (
        <div>
            <h1>JWT Token Tracker</h1>
            {token ? (
                <JWTDecoder token={token} onLogout={handleLogout} />
            ) : (
                <p>Please log in.</p>
            )}
        </div>
    );
};

export default App;
