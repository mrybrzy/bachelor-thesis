import React, {useEffect, useState} from 'react';
import {Alert, Button, Col, Container, Form, Row} from 'react-bootstrap';
import {useNavigate} from 'react-router-dom';
import {displayErrorMessage, postRequest} from '../Auth';
import {useTranslation} from 'react-i18next';

import {useAuth} from '../AuthContext';


export const Login = () => {
    const {t, ready} = useTranslation();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [validated, setValidated] = useState(false);
    const navigate = useNavigate();
    const [errorMessage, setErrorMessage] = useState('');
    const {login} = useAuth();

    const handleLogin = async (event) => {
        event.preventDefault();
        const form = event.currentTarget;

        if (form.checkValidity() === false) {
            event.stopPropagation();
            setValidated(true);
            return;
        }

        setValidated(true);

        const response = await postRequest('/api/public/login', {
            email,
            password,
        }, false);
        if (response.status === 200) {
            login();
            navigate("/home");
        } else {
            setErrorMessage(response.error);
        }
    };

    useEffect(() => {
        const clear = displayErrorMessage(errorMessage, setErrorMessage);
        return clear;
    }, [errorMessage]);
    if (!ready) return null;
    return (
        <Container>
            {errorMessage && (
                <div className="w-100 px-3 pt-3">
                    <Alert variant="danger" className="w-100 mb-0">
                        {errorMessage}
                    </Alert>
                </div>
            )}
            <Row className="justify-content-md-center">
                <Col xs={12} md={6}>
                    <h2 className="text-center my-4">{t('auth.login')}</h2>
                    <Form noValidate validated={validated} onSubmit={handleLogin}>
                        <Form.Group controlId="formEmail">
                            <Form.Label>{t('auth.email')}</Form.Label>
                            <Form.Control
                                type="email"
                                placeholder={t('enter.email')}
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                {t('error.invalidEmail')}
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group controlId="formPassword">
                            <Form.Label>{t('auth.password')}</Form.Label>
                            <Form.Control
                                type="password"
                                placeholder={t('enter.password')}
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                {t('error.invalidPassword')}
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Button variant="primary" type="submit" className="w-100">
                            {t('auth.login')}
                        </Button>
                    </Form>
                </Col>
            </Row>
        </Container>
    );
};

export default Login;
