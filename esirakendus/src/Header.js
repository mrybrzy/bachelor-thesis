import React, {useState} from "react";
import {Link} from "react-router-dom";
import {Button, Container, Nav, Navbar} from "react-bootstrap";
import {handleLogout} from "./Auth";

const Header = () => {
    const [open, setOpen] = useState(false);
    const toggleCollapse = () => setOpen(!open);

    return (
        <Navbar expand="lg" bg="light" variant="light" fixed="top">
            <Container>
                <Navbar.Brand as={Link} to="/">
                    <strong>MyBudgetApp</strong>
                </Navbar.Brand>
                <Navbar.Toggle aria-controls="navbar-nav" onClick={toggleCollapse}/>
                <Navbar.Collapse id="navbar-nav" in={open}>
                    <Nav className="ms-auto">
                        <Nav.Item>
                            <Button variant="link" as={Link} to="/" className="nav-link">
                                Home
                            </Button>
                        </Nav.Item>
                        <Nav.Item>
                            <Button variant="link" as={Link} to="/budget" className="nav-link">
                                Budgets
                            </Button>
                        </Nav.Item>
                        <Nav.Item>
                            <Button variant="link" as={Link} to="/savings" className="nav-link">
                                Savings
                            </Button>
                        </Nav.Item>
                        <Nav.Item>
                            <Button variant="outline-danger" onClick={handleLogout}>Logout</Button>

                        </Nav.Item>
                    </Nav>
                </Navbar.Collapse>
            </Container>
        </Navbar>

    );
};

export default Header;
