import React, {useState} from "react";
import {Alert, Button, Col, Container, Form, Row} from "react-bootstrap";
import {postRequest} from "./Auth";
import {useNavigate} from "react-router-dom";
import {useTranslation} from "react-i18next";

const Register = () => {
    const {t} = useTranslation();
    const [formData, setFormData] = useState({
        name: "",
        email: "",
        password: "",
        passwordRepeated: "",
    });
    const [emailError, setEmailError] = useState("");
    const [passwordError, setPasswordError] = useState("");
    const [matchError, setMatchError] = useState("");
    const navigate = useNavigate();

    const validateEmail = (email) => {
        const emailPattern = /^[\w-]+@[\w-]+\.[\w-]{2,4}$/;
        setEmailError(emailPattern.test(email) ? "" : t("register.emailError"));
    };

    const validatePassword = (password) => {
        let errors = [];
        if (password.length < 8) {
            errors.push(t("register.passwordError"));
        }
        if (!/[A-Za-z]/.test(password)) {
            errors.push(t("register.passwordError"));
        }
        if (!/\d/.test(password)) {
            errors.push(t("register.passwordError")); //todo
        }
        setPasswordError(errors.join(" "));
    };

    const handleChange = (e) => {
        const {name, value} = e.target;
        setFormData({...formData, [name]: value});

        if (name === "email") validateEmail(value);
        if (name === "password") validatePassword(value);
        if (name === "passwordRepeated") {
            setMatchError(value === formData.password ? "" : t("register.matchError"));
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (emailError || passwordError || matchError) return;
        const registerResponse = await postRequest('/api/public/register', formData, false);
        if (registerResponse.status === 201) {
            console.log("Form Submitted", formData);
            alert(t("register.registerSuccess"));
            const loginResponse = await postRequest('/api/public/login', {
                email: formData.email,
                password: formData.password,
            }, false);
            if (loginResponse.status === 200) {
                navigate("/budget")
            }
        } else {
            window.alert(t("register.registerFail"));
        }
    };

    return (
        <Container className="mt-5" style={{maxWidth: "400px"}}>
            <Row className="justify-content-md-center">
                <Col>
                    <h2>{t("register.title")}</h2>
                    <Form onSubmit={handleSubmit}>
                        <Form.Group className="mb-3">
                            <Form.Label>{t("register.name")}</Form.Label>
                            <Form.Control
                                type="text"
                                placeholder={t("register.name")}
                                name="name"
                                value={formData.name}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>{t("register.email")}</Form.Label>
                            <Form.Control
                                type="email"
                                placeholder={t("register.email")}
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                required
                            />
                            {emailError && <Alert variant="danger" className="mt-2">{emailError}</Alert>}
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>{t("register.password")}</Form.Label>
                            <Form.Control
                                type="password"
                                placeholder={t("register.password")}
                                name="password"
                                value={formData.password}
                                onChange={handleChange}
                                required
                            />
                            {passwordError && <Alert variant="danger" className="mt-2">{passwordError}</Alert>}
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>{t("register.repeatPassword")}</Form.Label>
                            <Form.Control
                                type="password"
                                placeholder={t("register.repeatPassword")}
                                name="passwordRepeated"
                                value={formData.passwordRepeated}
                                onChange={handleChange}
                                required
                            />
                            {matchError && <Alert variant="danger" className="mt-2">{matchError}</Alert>}
                        </Form.Group>
                        <Button variant="primary" type="submit" className="w-100">
                            {t("register.title")}
                        </Button>
                    </Form>
                </Col>
            </Row>
        </Container>
    );
};

export default Register;
