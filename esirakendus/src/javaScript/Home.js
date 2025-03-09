import {useNavigate} from "react-router-dom";
import {Button} from "react-bootstrap";
import React, {useState} from "react";
import CategoryItemModal from "./CategoryItemModal";
import DialogModal from "./DialogModal";


export const Home = () => {
    const navigate = useNavigate();

    const handleLogout = () => {
        localStorage.removeItem("username");
        localStorage.removeItem("token");
        navigate("/login");
    };

    const [showCategoryModal, setShowCategoryModal] = useState(false);

    const handleShowCategoryModal = () => setShowCategoryModal(true);

    const handleHideCategoryModal = () => setShowCategoryModal(false);

    // todo if new category is created, maybe save it to paste into budget creating form

    return (
        <div>
            <div>
                <Button variant="danger" onClick={handleLogout} className="w-100">
                    Logout
                </Button>
            </div>

            <div>
                <Button variant="primary" onClick={handleShowCategoryModal}>
                    Open Category Item Modal
                </Button>
                <DialogModal
                    show={showCategoryModal}
                    handleClose={handleHideCategoryModal}
                    modalTitle="Chose category"
                    modalBody={<CategoryItemModal onHide={handleHideCategoryModal} show={showCategoryModal}/>}
                />
            </div>

        </div>
    );
};
