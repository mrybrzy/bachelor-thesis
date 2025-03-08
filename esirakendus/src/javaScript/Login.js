import React, { useEffect, useState } from 'react';
import { Form, Button, Container, Row, Col } from 'react-bootstrap';
import axios from "axios";
import { useNavigate } from "react-router-dom";

export const Login = () => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [validated, setValidated] = useState(false);
    const navigate = useNavigate(); // Initialize navigate

    useEffect(() => {
        // If there's a token already, redirect to Home page.
        if (localStorage.getItem("token")) {
            navigate("/"); // If already logged in, redirect to Home
        }
    }, [navigate]); // Runs only once when the component mounts

    const handleLogin = async (event) => {
        event.preventDefault(); // Prevents page reload

        try {
            const result = await axios.post('/api/public/login', {
                "email": email,
                "password": password,
            });
            console.log('Login successful');
            localStorage.setItem("username", email);
            localStorage.setItem("token", result.data);
            navigate("/");
        } catch (error) {
            console.error('Login failed', error);
            window.alert('Login failed. Please check your credentials and try again.');
        }
    };

    return (
        <Container>
            <Row className="justify-content-md-center">
                <Col xs={12} md={6}>
                    <h2 className="text-center my-4">Login</h2>
                    <Form noValidate validated={validated} onSubmit={handleLogin}>
                        <Form.Group controlId="formEmail">
                            <Form.Label>Email address</Form.Label>
                            <Form.Control
                                type="email"
                                placeholder="Enter email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Please provide a valid email address.
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Form.Group controlId="formPassword">
                            <Form.Label>Password</Form.Label>
                            <Form.Control
                                type="password"
                                placeholder="Password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                            <Form.Control.Feedback type="invalid">
                                Please provide a password.
                            </Form.Control.Feedback>
                        </Form.Group>

                        <Button variant="primary" type="submit" className="w-100">
                            Login
                        </Button>
                    </Form>
                </Col>
            </Row>
        </Container>
    );
};

export default Login;
