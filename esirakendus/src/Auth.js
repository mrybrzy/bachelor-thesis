import axios from "axios";
import {jwtDecode} from "jwt-decode";

export const getToken = async () => {
    try {
        const response = await axios.get("/api/public/validate-token", {withCredentials: true});
        return response.data;
    } catch (error) {
        console.error("Error validating token", error);
        return null;
    }
};

export const isTokenValid = async () => {
    try {
        const token = await getToken();
        if (!token) return false;

        const decoded = jwtDecode(token);
        if (!decoded.exp) return false;

        const expTime = decoded.exp * 1000;
        return Date.now() < expTime;
    } catch (error) {
        console.error("Invalid token", error);
        return false;
    }
};


export const handleLogout = async () => {
    try {
        const response = await axios.post('/api/public/logout', {}, {withCredentials: true});
        window.location.href = "/login"
    } catch (error) {
        console.error("Logout failed:", error);
    }
};


export const validateToken = () => {
    const token = getToken();
    if (!isTokenValid(token)) {
        handleLogout()
    }
}
