import React, {useEffect, useState} from "react";
import {getToken, handleLogout, isTokenValid} from "./Auth";
import {jwtDecode} from "jwt-decode";

const App = () => {
    const [timeLeft, setTimeLeft] = useState(null);
    const [isExpired, setIsExpired] = useState(false);

    useEffect(() => {
        const checkTokenValidity = async () => {
            const valid = await isTokenValid();
            if (!valid) {
                setIsExpired(true);
                handleLogout();
                return;
            }

            const token = await getToken();
            if (token) {
                const decoded = jwtDecode(token);
                if (decoded.exp) {
                    const expTime = decoded.exp * 1000;
                    updateTimeLeft(expTime);
                }
            }
        };

        const updateTimeLeft = (expTime) => {
            const interval = setInterval(async () => {
                const timeRemaining = Math.max(0, Math.floor((expTime - Date.now()) / 1000));
                setTimeLeft(timeRemaining);
                if (timeRemaining === 0) {
                    clearInterval(interval);
                    setIsExpired(true);
                    handleLogout();
                }
            }, 1000);
        };

        checkTokenValidity();
        const validationInterval = setInterval(checkTokenValidity, 10000); // Check every 10 seconds

        return () => clearInterval(validationInterval);
    }, []);

    return (
        <div>
            <div>
                <button onClick={handleLogout}>Logout</button>
            </div>
            {timeLeft !== null && (
                <div>
                    <p>Token expires in: {timeLeft} seconds</p>
                </div>
            )}
            {isExpired && (
                <div>
                    <p style={{color: "red"}}>Token has expired</p>
                </div>
            )}
        </div>
    );
};

export default App;
