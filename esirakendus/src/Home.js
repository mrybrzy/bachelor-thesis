import React from "react";
import {handleLogout} from "./Auth";
import {Button} from "react-bootstrap";


export const Home = () => {

    return (
        <div>
            <div>
                <Button onClick={handleLogout}>Logout</Button>
            </div>
        </div>
    );
};
