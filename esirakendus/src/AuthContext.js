import React, {createContext, useCallback, useContext, useEffect, useState} from "react";
import {handleLogout, isTokenValid} from "./Auth";

export const AuthContext = createContext();

export const AuthProvider = ({children}) => {
    const [isAuthenticated, setIsAuthenticated] = useState(false);
    const [showExpiredMessage, setShowExpiredMessage] = useState(false);

    const login = useCallback(() => {
        setIsAuthenticated(true);
        setShowExpiredMessage(false);
    }, []);

    const logout = useCallback(async () => {
        await handleLogout();
        setIsAuthenticated(false);
    }, []);

    const checkTokenValidity = useCallback(async () => {
        const valid = await isTokenValid();
        if (valid !== isAuthenticated) {
            setIsAuthenticated(valid);
            if (!valid) {
                await logout();
            }
        }
    }, [isAuthenticated, logout]);

    useEffect(() => {
        checkTokenValidity();
        const validationInterval = setInterval(checkTokenValidity, 10000);
        return () => clearInterval(validationInterval);
    }, [checkTokenValidity]);

    const value = {
        isAuthenticated,
        showExpiredMessage,
        login,
        logout
    };

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (context === undefined) {
        throw new Error('useAuth must be used within an AuthProvider');
    }
    return context;
};