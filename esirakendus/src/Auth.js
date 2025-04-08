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

export const checkTokenValidity = async (token) => {
    try {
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
        await axios.post('/api/public/logout', {}, {withCredentials: true});
        window.location.href = "/login"
    } catch (error) {
        console.error("Logout failed:", error);
    }
};


export const getRequest = async (url) => {
    try {
        const valid = await isTokenValid();
        if (!valid) {
            console.log("Token is not valid. Please log in again.");
            return;
        }

        const token = await getToken();
        if (!token) {
            console.log("No token available.");
            return;
        }
        return await axios.get(url, {
            headers: {
                Authorization: `Bearer ${token}`,
            },
        });
    } catch (error) {
        console.error("Error making GET request", error);
    }
};

export const postRequest = async (url, payload, needsAuthentication = true) => {
    try {
        let headers = {};

        if (needsAuthentication) {
            const token = await getToken();
            if (!token) {
                throw new Error("No authentication token available.");
            }

            const valid = await checkTokenValidity(token);
            if (!valid) {
                throw new Error("Token is not valid. Please log in again.");
            }

            headers.Authorization = `Bearer ${token}`;
        }

        const response = await axios.post(url, payload, { headers });
        return response; // Ensure a valid response object is returned
    } catch (error) {
        console.error("Error making POST request", error);
        // throw error; // Ensure the error is rethrown so the caller can handle it
    }
};

export const deleteRequest = async (url) => {
    try {
        const valid = await isTokenValid();
        if (!valid) {
            console.log("Token is not valid. Please log in again.");
            return;
        }

        const token = await getToken();
        if (!token) {
            console.log("No token available.");
            return;
        }

        return await axios.delete(url, {
            headers: {
                Authorization: `Bearer ${token}`,
            },
        });
    } catch (error) {
        console.error("Error making DELETE request", error);
        return null;
    }
};

export const getUser = async () => {

    const token = await getToken();


    if (!token || typeof token !== "string") {
        console.warn("No valid token found");
        return null;
    }

    try {
        const user = jwtDecode(token);
        return user.sub;
    } catch (error) {
        console.error("Invalid token:", error);
        return null;
    }
};


export const formatDate = (dateString) => {
    if (!dateString) return "";
    const date = new Date(dateString);
    const options = {day: '2-digit', month: 'long', year: 'numeric'};
    return date.toLocaleDateString('en-GB', options);
};

