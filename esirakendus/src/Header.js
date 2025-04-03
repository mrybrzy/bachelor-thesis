import React, {useState} from "react";
import {Link} from "react-router-dom";
import {Button, Container, Nav, Navbar} from "react-bootstrap";
import {handleLogout} from "./Auth";

const Header = ({isLoggedIn}) => {
    const [open, setOpen] = useState(false);
    const toggleCollapse = () => setOpen(!open);
// todo add  Home when exists
    return (
        <Navbar expand="lg" bg="light" variant="light" fixed="top">
            <Container>
                <Navbar.Brand as={Link} to="/budget">
                    <strong>MyBudgetApp</strong>
                </Navbar.Brand>
                <Navbar.Toggle aria-controls="navbar-nav" onClick={toggleCollapse}/>
                <Navbar.Collapse id="navbar-nav" in={open}>
                    <Nav className="ms-auto">
                        {!isLoggedIn ? (
                            <>
                                <Nav.Item>
                                    <Button variant="link" as={Link} to="/login" className="nav-link">
                                        Login
                                    </Button>
                                </Nav.Item>
                                <Nav.Item>
                                    <Button variant="link" as={Link} to="/register" className="nav-link">
                                        Register
                                    </Button>
                                </Nav.Item>
                            </>
                        ) : (
                            <>
                                {/*<Nav.Item>*/}
                                {/*    <Button variant="link" as={Link} to="/" className="nav-link">*/}
                                {/*        Home*/}
                                {/*    </Button>*/}
                                {/*</Nav.Item>*/}
                                <Nav.Item>
                                    <Button variant="link" as={Link} to="/expense" className="nav-link">
                                        Expenses
                                    </Button>
                                </Nav.Item>
                                <Nav.Item>
                                    <Button variant="link" as={Link} to="/saving" className="nav-link">
                                        Savings
                                    </Button>
                                </Nav.Item>
                                <Nav.Item style={{display: "flex", justifyContent: "center", alignItems: "center"}}>
                                    <Button variant="outline-danger" onClick={handleLogout}>Logout</Button>
                                </Nav.Item>
                            </>
                        )}
                    </Nav>
                </Navbar.Collapse>
            </Container>
        </Navbar>
    );
};

export default Header;
