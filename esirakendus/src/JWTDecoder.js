import React, { useState, useEffect } from "react";
import { jwtDecode } from "jwt-decode";

const decodeToken = (token) => {
    try {
        const decoded = jwtDecode(token);
        if (decoded.exp) {
            return decoded.exp * 1000;
        }
    } catch (error) {
        console.error("Invalid token", error);
    }
    return null;
};

const calculateTimeLeft = (expTime) => {
    const now = Date.now();
    return expTime ? Math.max(expTime - now, 0) : 0;
};

const useTokenExpiration = (token, onLogout) => {
    const [timeLeft, setTimeLeft] = useState(() => {
        const expTime = decodeToken(token);
        return calculateTimeLeft(expTime);
    });

    useEffect(() => {
        if (!token) {
            onLogout();
            return;
        }

        const expTime = decodeToken(token);
        if (expTime === null) {
            onLogout();
            return;
        }

        setTimeLeft(calculateTimeLeft(expTime));
    }, [token, onLogout]);

    useEffect(() => {
        if (!timeLeft) return;

        const interval = setInterval(() => {
            setTimeLeft((prev) => {
                const newTime = prev > 1000 ? prev - 1000 : 0;
                if (newTime === 0) onLogout();
                return newTime;
            });
        }, 1000);

        return () => clearInterval(interval);
    }, [timeLeft, onLogout]);

    return timeLeft;
};

const JWTDecoder = ({ token, onLogout }) => {
    const timeLeft = useTokenExpiration(token, onLogout);

    return (
        <div>
            <h3>JWT Token Expiration Tracker</h3>
            {timeLeft > 0 ? (
                <p>Token expires in: {Math.ceil(timeLeft / 1000)} seconds</p>
            ) : (
                <>
                    <p style={{color: "red"}}>Token has expired</p>
                    {onLogout()}
                </>
            )}
        </div>
    );
}


export default JWTDecoder;
