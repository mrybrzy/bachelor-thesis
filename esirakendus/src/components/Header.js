import React, {useState} from "react";
import {Link} from "react-router-dom";
import {Button, Container, Nav, Navbar, NavDropdown} from "react-bootstrap";
import {handleLogout} from "../Auth";
import {useTranslation} from "react-i18next";

const Header = ({isLoggedIn}) => {

    const [open, setOpen] = useState(false);
    const {t, i18n, ready} = useTranslation();
    const toggleCollapse = () => setOpen(!open);

    const changeLanguage = (lng) => {
        i18n.changeLanguage(lng);
        document.documentElement.lang = lng;
    };

    if (!ready) return null;


    const LanguageSelector = () => (
        <NavDropdown
            title={
                i18n.language === "et"
                    ? t("language.estonian")
                    : t("language.english")
            }
            id="language-dropdown"
        >
            <NavDropdown.Item
                onClick={() => {
                    changeLanguage("et");
                    toggleCollapse();
                }}
            >
                🇪🇪 {t("language.estonian")}
            </NavDropdown.Item>
            <NavDropdown.Item
                onClick={() => {
                    changeLanguage("en");
                    toggleCollapse();
                }}
            >
                🇬🇧 {t("language.english")}
            </NavDropdown.Item>
        </NavDropdown>
    );

    return (
        <Navbar expand="lg" bg="light" variant="light" fixed="top">
            <Container>
                <Navbar.Brand as={Link} to="/">
                    <img
                        src="/sendisemu.png"
                        alt="Logo"
                        width="30px"
                        height="30px"
                        className="d-inline-block align-top me-2"
                    />
                    <strong>SendiSemu</strong>
                </Navbar.Brand>
                <Navbar.Toggle aria-controls="navbar-nav" onClick={toggleCollapse}/>
                <Navbar.Collapse id="navbar-nav" in={open}>
                    <Nav className="ms-auto align-items-center">
                        {!isLoggedIn ? (
                            <>
                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/login"
                                        className="nav-link"
                                        onClick={toggleCollapse}
                                    >
                                        {t("auth.login")}
                                    </Button>
                                </Nav.Item>
                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/register"
                                        className="nav-link"
                                        onClick={toggleCollapse}
                                    >
                                        {t("auth.register")}
                                    </Button>
                                </Nav.Item>
                            </>
                        ) : (
                            <>
                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/notifications"
                                        className="nav-link"
                                        onClick={toggleCollapse}
                                    >
                                        Notifications
                                    </Button>
                                </Nav.Item>
                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/expense"
                                        className="nav-link"
                                        onClick={toggleCollapse}
                                    >
                                        {t("budget.expenses")}
                                    </Button>
                                </Nav.Item>

                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/saving"
                                        className="nav-link"
                                        onClick={toggleCollapse}
                                    >
                                        {t("budget.savings")}
                                    </Button>
                                </Nav.Item>
                                <Nav.Item className="mx-2">
                                    <Button variant="outline-danger" onClick={handleLogout}>
                                        {t("auth.logout")}
                                    </Button>
                                </Nav.Item>
                            </>
                        )}
                        <LanguageSelector/>
                    </Nav>
                </Navbar.Collapse>
            </Container>
        </Navbar>
    );
};

export default Header;
