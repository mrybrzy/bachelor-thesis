import React, {createContext, useEffect, useState} from "react";
import {handleLogout, isTokenValid} from "./Auth";

export const AuthContext = createContext();

export const AuthProvider = ({children}) => {
    const [isAuthenticated, setIsAuthenticated] = useState(true);
    const [showExpiredMessage, setShowExpiredMessage] = useState(false);

    useEffect(() => {
        const checkTokenValidity = async () => {

            const valid = await isTokenValid();
            setIsAuthenticated(valid);

            if (!valid) {
                handleLogout();
                setShowExpiredMessage(true);
            }
        };

        checkTokenValidity();
        const validationInterval = setInterval(checkTokenValidity, 10000);

        return () => clearInterval(validationInterval);
    }, []);

    return (
        <AuthContext.Provider value={{isAuthenticated, showExpiredMessage}}>
            {children}
        </AuthContext.Provider>
    );
};
