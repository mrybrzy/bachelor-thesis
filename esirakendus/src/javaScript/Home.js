import {useNavigate} from "react-router-dom";
import {Button} from "react-bootstrap";
import {useState} from "react";
import FormComponent from "./FormComponent";
import ItemModal from "./ItemModal";


export const Home = () => {
    const navigate = useNavigate();

    const handleLogout = () => {
        localStorage.removeItem("username");
        localStorage.removeItem("token");
        navigate("/login");
    };

    const [showModal, setShowModal] = useState(false);

    const handleShow = () => setShowModal(true);
    const handleHide = () => setShowModal(false);

    return (
        <div>
            <div>
                <Button variant="danger" onClick={handleLogout} className="w-100">
                    Logout
                </Button>
            </div>

            <FormComponent/>
            <div className="mt-3">
                <Button variant="primary" onClick={handleShow} className="w-100">
                    Show Items
                </Button>
            </div>
            <ItemModal show={showModal} onHide={handleHide}/>
        </div>
    );
};
