import axios from "axios";
import {jwtDecode} from "jwt-decode";

export const getToken = async () => {
    try {
        const response = await axios.get("/api/public/validate-token", {withCredentials: true});
        return response.data;
    } catch (error) {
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
        return false;
    }
};


export const handleLogout = async () => {
    try {
        await axios.post('/api/public/logout', {}, {withCredentials: true});
        window.location.href = "/login"
    } catch (error) {
        return {error: getErrorMessage(error)};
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
            return;
        }
        return await axios.get(url, {
            headers: {
                Authorization: `Bearer ${token}`,
            },
        });
    } catch (error) {
        return {error: getErrorMessage(error)};
    }
};

export const postRequest = async (url, payload, needsAuthentication = true) => {
    try {
        let headers = {};

        if (needsAuthentication) {
            const token = await getToken();
            if (!token) {
                return;
            }
            const valid = await checkTokenValidity(token);
            if (!valid) {
                return;
            }
            headers.Authorization = `Bearer ${token}`;
        }
        return await axios.post(url, payload, {headers});
    } catch (error) {
        return {error: getErrorMessage(error)};
    }
};

export const deleteRequest = async (url) => {
    try {
        const valid = await isTokenValid();
        if (!valid) {
            return;
        }

        const token = await getToken();
        if (!token) {
            return;
        }

        return await axios.delete(url, {
            headers: {
                Authorization: `Bearer ${token}`,
            },
        });
    } catch (error) {
        return {error: getErrorMessage(error)};
    }
};

export const getUser = async () => {
    const token = await getToken();

    if (!token || typeof token !== "string") {
        return null;
    }

    try {
        const user = jwtDecode(token);
        return user.sub;
    } catch (error) {
        return {error: getErrorMessage(error)};
    }
};


export const formatDate = (dateString) => {
    if (!dateString) return "";
    const date = new Date(dateString);
    const options = {day: '2-digit', month: 'long', year: 'numeric'};
    return date.toLocaleDateString('en-GB', options);
};

export const convertToEmoji = (unicode) => {
    return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
};

export const getErrorMessage = (error) => {
    if (error?.response) {
        const {status, data} = error.response;

        if (data?.message) return data.message;

        switch (status) {
            case 400:
                return "Bad request. Please check your input.";
            case 401:
                return "Unauthorized. Please log in.";
            case 403:
                return "You don't have permission to do this.";
            case 404:
                return "Not found. The requested resource doesn't exist.";
            case 500:
                return "Server error. Please try again later.";
            default:
                return `Unexpected error (status ${status}).`;
        }
    }

    if (error?.message) {
        return error.message;
    }

    if (typeof error === "string") {
        return error;
    }

    return "Something went wrong. Please try again.";
};

export const displayErrorMessage = (errorMessage, setErrorMessage, hide) => {
    if (hide) {
        if (errorMessage) {
            const timer = setTimeout(() => {
                setErrorMessage("");
            }, 3000);

            return () => clearTimeout(timer);
        }
    }
};
