import React, { useState, useEffect } from "react";
import { jwtDecode } from "jwt-decode";

const JWTDecoder = ({ token, onLogout }) => {
    const [timeLeft, setTimeLeft] = useState(null);

    useEffect(() => {
        if (!token) return;

        try {
            const decoded = jwtDecode(token);
            if (decoded.exp) {
                const expTime = decoded.exp * 1000; // Convert to milliseconds
                const now = Date.now();
                const remaining = expTime - now;

                setTimeLeft(remaining > 0 ? remaining : 0);

                if (remaining <= 0) {
                    onLogout(); // Logout when expired
                }
            }
        } catch (error) {
            console.error("Invalid token", error);
            onLogout(); // Logout if token is invalid
        }
    }, [token, onLogout]);

    useEffect(() => {
        if (!timeLeft) return;

        const interval = setInterval(() => {
            setTimeLeft((prev) => (prev > 1000 ? prev - 1000 : 0));

            if (timeLeft <= 1000) {
                clearInterval(interval);
                onLogout();
            }
        }, 1000);

        return () => clearInterval(interval);
    }, [timeLeft, onLogout]);

    return (
        <div>
            <h3>JWT Token Expiration Tracker</h3>
            {timeLeft > 0 ? (
                <p>Token expires in: {Math.ceil(timeLeft / 1000)} seconds</p>
            ) : (
                <p style={{ color: "red" }}>Token has expired</p>
            )}
        </div>
    );
};

export default JWTDecoder;
