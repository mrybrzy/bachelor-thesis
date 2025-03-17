import React, {useEffect, useState} from "react";
import JWTDecoder from "./JWTDecoder";
import {handleLogout, validateToken} from "./auth";

const App = () => {
    const [token, setToken] = useState(null);


    useEffect(() => {
        const fetchToken = async () => {
            const tokenData = await validateToken();
            setToken(tokenData);
        };

        fetchToken();
    }, []);

    const logout = async () => {
        console.log("logout called")
        await handleLogout();
        setToken(null);
        window.location.href = "/login"
    };

    return (
        <div>
            <div>
                <button onClick={logout}>Logout</button>
            </div>
            {token ? (
                <JWTDecoder token={token} onLogout={logout} />
            ) : (
                <p>Please log in.</p>
            )}
        </div>

    );
};

export default App;
