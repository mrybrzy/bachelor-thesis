import React, {useEffect, useState} from 'react';
import {Alert, Button, Col, Container, Form, Row} from 'react-bootstrap';
import {useNavigate} from 'react-router-dom';
import {displayErrorMessage, postRequest} from '../Auth';
import {useTranslation} from 'react-i18next';
import {useAuth} from '../AuthContext';

const Login = () => {
    const {t, ready} = useTranslation();
    const [formData, setFormData] = useState({email: '', password: ''});
    const [errorMessage, setErrorMessage] = useState('');
    const [validated, setValidated] = useState(false);
    const navigate = useNavigate();
    const {login} = useAuth();

    const handleChange = (e) => {
        const {name, value} = e.target;
        setFormData(prev => ({...prev, [name]: value}));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        const form = e.currentTarget;

        if (form.checkValidity() === false) {
            e.stopPropagation();
            setValidated(true);
            return;
        }

        const response = await postRequest('/api/public/login', formData, false);
        if (response.status === 200) {
            login();
            navigate("/");
        } else {
            setErrorMessage(response.error || t('auth.loginFail'));
        }

        setValidated(true);
    };

    useEffect(() => {
        const clear = displayErrorMessage(errorMessage, setErrorMessage);
        return clear;
    }, [errorMessage]);

    if (!ready) return null;

    return (
        <Container className="mt-5" style={{maxWidth: "400px"}}>
            <Row className="justify-content-md-center">
                <Col>
                    <h2 className="text-center my-4">{t('auth.login')}</h2>
                    <Form noValidate validated={validated} onSubmit={handleSubmit}>
                        <Form.Group className="mb-3">
                            <Form.Label>{t('auth.email')}</Form.Label>
                            <Form.Control
                                type="email"
                                placeholder={t('enter.email')}
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                {t('error.invalidEmail')}
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>{t('auth.password')}</Form.Label>
                            <Form.Control
                                type="password"
                                placeholder={t('enter.password')}
                                name="password"
                                value={formData.password}
                                onChange={handleChange}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                {t('error.invalidPassword')}
                            </Form.Control.Feedback>
                        </Form.Group>

                        {errorMessage && (
                            <Alert variant="danger" className="mt-2">
                                {errorMessage}
                            </Alert>
                        )}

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
