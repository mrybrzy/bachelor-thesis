import React, {useEffect, useState} from "react";

import JWTDecoder from "./JWTDecoder";
import {handleLogout, validateToken} from "./auth";


export const Home = () => {
    const [token, setToken] = useState(null);


    useEffect(() => {
        const fetchToken = async () => {
            const tokenData = await validateToken();
            setToken(tokenData);
        };

        fetchToken();
    }, []);
    return (
        <div>
            <div>
                <p>Token is valid</p>
                <button onClick={handleLogout}>Logout</button>
            </div>
            <h1>JWT Token Tracker</h1>
            {token ? (
                <JWTDecoder token={token} onLogout={handleLogout}/>
            ) : (
                <p>l</p>
            )}
        </div>
    );
};
