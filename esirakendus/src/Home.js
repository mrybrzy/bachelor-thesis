import {useNavigate} from "react-router-dom";
import {Button} from "react-bootstrap";
import React from "react";


export const Home = () => {
    const navigate = useNavigate();
    console.log(localStorage.getItem("token"))

    const handleLogout = () => {
        localStorage.removeItem("username");
        localStorage.removeItem("token");
        navigate("/login");
    };

    return (
        <div>
            <div>
                <Button variant="danger" onClick={handleLogout} className="w-100">
                    Logout
                </Button>
            </div>
        </div>
    );
};
