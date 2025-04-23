import axios from "axios";
import {jwtDecode} from "jwt-decode";
import i18n from "../i18n";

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


export const handleLogout = async (showExpiredMessage = false) => {
    try {
        await axios.post('/api/public/logout', {}, {withCredentials: true});
        if (!showExpiredMessage) {
            window.location.href = "/login";
        }
        return {showExpiredMessage: showExpiredMessage};
    } catch (error) {
        return {error: getErrorMessage(error)};
    }
};


export const getRequest = async (url) => {
    try {
        const valid = await isTokenValid();
        if (!valid) {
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

export const formatDate = (dateString, language) => {
    if (!dateString) return "";

    const date = new Date(dateString);
    const options = {day: '2-digit', month: 'long', year: 'numeric'};

    return date.toLocaleDateString(language, options);
};


export const convertToEmoji = (unicode) => {
    return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
};

export const getErrorMessage = (error) => {
    if (error?.response) {
        const {status, data} = error.response;

        if (data?.message) {
            const translated = i18n.t(`error.${data.message}`);
            return translated !== `error.${data.message}` ? translated : data.message;
        }

        switch (status) {
            case 400:
                return i18n.t("error.badRequest");
            case 401:
                return i18n.t("error.unauthorized");
            case 403:
                return i18n.t("error.forbidden");
            case 404:
                return i18n.t("error.notFound");
            case 405:
                return i18n.t("error.notAllowed");
            case 500:
                return i18n.t("error.serverError");
            default:
                return i18n.t("error.unexpected");
        }
    }

    if (error?.message) {
        const translated = i18n.t(`errors.${error.message}`);
        return translated !== `errors.${error.message}` ? translated : error.message;
    }

    if (typeof error === "string") {
        const translated = i18n.t(`errors.${error}`);
        return translated !== `errors.${error}` ? translated : error;
    }

    return i18n.t("errors.default");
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
