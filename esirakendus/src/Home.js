import React from "react";
import {handleLogout} from "./Auth";


export const Home = () => {

    return (
        <div>
            <div>
                <button onClick={handleLogout}>Logout</button>
            </div>
        </div>
    );
};
