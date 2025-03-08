import {useNavigate} from "react-router-dom";
import {Button} from "react-bootstrap";
import FormComponent from "./FormComponent";

export const Home = () => {
    const navigate = useNavigate();


    const handleLogout = () => {
        localStorage.removeItem("username");
        localStorage.removeItem("token");
        navigate("/login");
    };
    return (
        <div>
            <div>
                fuck yeah
                <Button variant="danger" onClick={handleLogout} className="w-100">
                    Logout
                </Button>
            </div>
            <div>
                <FormComponent/>
            </div>
        </div>
    );
};
