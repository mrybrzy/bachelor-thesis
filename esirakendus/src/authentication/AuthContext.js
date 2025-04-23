import React, {createContext, useCallback, useContext, useEffect, useState} from "react";
import {handleLogout, isTokenValid} from "./Auth";
import LoggedOutModal from "../modal/LoggedOutModal";

export const AuthContext = createContext();

export const AuthProvider = ({children}) => {
    const [isAuthenticated, setIsAuthenticated] = useState(false);
    const [showExpiredMessage, setShowExpiredMessage] = useState(false);
    const closeExpiredMessage = useCallback(() => {
        setShowExpiredMessage(false);
    }, []);
    const login = useCallback(() => {
        setIsAuthenticated(true);
    }, []);

    const logout = useCallback(async () => {
        const result = await handleLogout(true);
        setIsAuthenticated(false);
        setShowExpiredMessage(result?.showExpiredMessage ?? true);
    }, []);

    const [loading, setLoading] = useState(true);

    const checkTokenValidity = useCallback(async () => {
        const valid = await isTokenValid();

        setLoading(false);

        if (valid && !isAuthenticated) {
            setIsAuthenticated(true);
        } else if (!valid && isAuthenticated) {
            await logout();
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
        logout,
        loading,
        setShowExpiredMessage,
        closeExpiredMessage
    };


    return (
        <AuthContext.Provider value={value}>
            {children}
            <LoggedOutModal
                isOpen={showExpiredMessage}
                onClose={closeExpiredMessage}
            />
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