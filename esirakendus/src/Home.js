import {useNavigate} from "react-router-dom";
import {Button} from "react-bootstrap";
import React from "react";
import CategoryItemModal from "./modal/CategoryItemModal";


export const Home = () => {
    const navigate = useNavigate();

    const handleLogout = () => {
        localStorage.removeItem("username");
        localStorage.removeItem("token");
        navigate("/login");
    };
    // todo if new category is created, maybe save it to paste into budget creating form

    return (
        <div>
            <div>
                <Button variant="danger" onClick={handleLogout} className="w-100">
                    Logout
                </Button>
            </div>

            <div>
                <CategoryItemModal/>
            </div>

        </div>
    );
};
