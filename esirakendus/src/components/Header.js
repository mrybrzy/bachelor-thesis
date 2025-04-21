import React, {useState} from "react";
import {Link} from "react-router-dom";
import {Button, Container, Nav, Navbar, NavDropdown} from "react-bootstrap";
import {handleLogout} from "../authentication/Auth";
import {useTranslation} from "react-i18next";
import {useNotifications} from '../notifications/NotificationProvider';
import {FaEnvelope} from 'react-icons/fa';

const Header = ({isLoggedIn}) => {
    const {notifications = []} = useNotifications() || {};
    const unreadCount = notifications.filter(n => !n.read).length;

    const {t, i18n, ready} = useTranslation();
    const [expanded, setExpanded] = useState(false);

    const changeLanguage = (lng) => {
        i18n.changeLanguage(lng);
        document.documentElement.lang = lng;
        setExpanded(false);
    };

    if (!ready) return null;

    const LanguageSelector = () => (
        <NavDropdown
            title={i18n.language === "et" ? t("language.estonian") : t("language.english")}
            id="language-dropdown"
        >
            <NavDropdown.Item onClick={() => changeLanguage("et")}>
                🇪🇪 {t("language.estonian")}
            </NavDropdown.Item>
            <NavDropdown.Item onClick={() => changeLanguage("en")}>
                🇬🇧 {t("language.english")}
            </NavDropdown.Item>
        </NavDropdown>
    );

    return (
        <Navbar expand="lg" bg="light" variant="light" fixed="top" expanded={expanded} onToggle={setExpanded}>
            <Container>
                <Navbar.Brand as={Link} to="/" onClick={() => setExpanded(false)}>
                    <img
                        src="/sendisemu.png"
                        alt="Logo"
                        width="30"
                        height="30"
                        className="d-inline-block align-top me-2"
                    />
                    <strong>SendiSemu</strong>
                </Navbar.Brand>
                <Navbar.Toggle aria-controls="navbar-nav"/>
                <Navbar.Collapse id="navbar-nav">
                    <Nav className="ms-auto align-items-center">
                        {!isLoggedIn ? (
                            <>
                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/login"
                                        className="nav-link"
                                        onClick={() => setExpanded(false)}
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
                                        onClick={() => setExpanded(false)}
                                    >
                                        {t("auth.register")}
                                    </Button>
                                </Nav.Item>
                                <LanguageSelector/>
                            </>
                        ) : (
                            <>
                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/"
                                        className="nav-link"
                                        onClick={() => setExpanded(false)}
                                    >
                                        {t("auth.home")}
                                    </Button>
                                </Nav.Item>
                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/expense"
                                        className="nav-link"
                                        onClick={() => setExpanded(false)}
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
                                        onClick={() => setExpanded(false)}
                                    >
                                        {t("budget.savings")}
                                    </Button>
                                </Nav.Item>

                                <Nav.Item>
                                    <Button
                                        variant="link"
                                        as={Link}
                                        to="/notifications"
                                        className="position-relative nav-link"
                                        style={{padding: '0.5rem 0.5rem', display: 'flex', alignItems: 'center'}}
                                        onClick={() => setExpanded(false)}
                                    >
                                        <div style={{position: 'relative'}}>
                                            <FaEnvelope size={20}/>
                                            {unreadCount > 0 && (
                                                <span
                                                    className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger"
                                                    style={{fontSize: '0.65rem', transform: 'translate(-30%, -50%)'}}
                                                >
                                                    {unreadCount > 9 ? '9+' : unreadCount}
                                                </span>
                                            )}
                                        </div>
                                    </Button>
                                </Nav.Item>

                                <LanguageSelector/>
                                <Nav.Item className="mx-2">
                                    <Button
                                        variant="outline-danger"
                                        onClick={() => {
                                            handleLogout();
                                            setExpanded(false);
                                        }}
                                    >
                                        {t("auth.logout")}
                                    </Button>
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
