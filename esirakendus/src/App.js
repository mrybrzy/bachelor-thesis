import React, { useState, useEffect } from "react";
import axios from "axios";

const App = () => {
    const [token, setToken] = useState(null);

    useEffect(() => {
        const validateToken = async () => {
            try {
                const response = await axios.get("/validate-token", { withCredentials: true });
                setToken(response.data);
            } catch (error) {
                console.error("Error validating token", error);
                setToken(null);
            }
        };

        validateToken();
    }, []);

    const handleLogout = () => {
        setToken(null);
        // You may also want to make a logout API call here
    };

    return (
        <div>
            <h1>JWT Token Tracker</h1>
            {token ? (
                <div>
                    <p>Token is valid</p>
                    <button onClick={handleLogout}>Logout</button>
                </div>
            ) : (
                <p>Please log in.</p>
            )}
        </div>
    );
};

export default App;
