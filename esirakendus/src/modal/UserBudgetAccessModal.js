import React, {useEffect, useState} from 'react';
import {Alert, Button, Form, ListGroup, Modal} from 'react-bootstrap';
import {getRequest, postRequest} from '../Auth';

const UserBudgetAccessModal = ({show, selectedBudgetId, handleClose, onModalClose}) => {
    const [mode, setMode] = useState('viewer');
    const [email, setEmail] = useState('');
    const [error, setError] = useState(null);
    const [successMessage, setSuccessMessage] = useState(null);
    const [userList, setUserList] = useState([]);

    useEffect(() => {
        if (show && selectedBudgetId) {
            const fetchUsers = async () => {
                try {
                    const response = await getRequest(`/api/user-budget-access/users/${selectedBudgetId}`);
                    if (response.status === 200) {
                        setUserList(response.data);
                    } else {
                        setError('Error fetching user data');
                    }
                } catch (err) {
                    setError('Error fetching user data');
                }
            };
            fetchUsers();
        }
    }, [show, selectedBudgetId]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError(null);
        setSuccessMessage(null);

        try {
            const response = await postRequest('/api/user-budget-access', {
                budgetId: selectedBudgetId,
                userEmail: email,
                role: mode
            });

            if (response.status === 201) {
                setSuccessMessage('Request successfully sent!');
                setTimeout(() => {
                    handleClose();
                    setEmail('');
                    setError('')
                    setMode('viewer');
                    setSuccessMessage('')
                    if (onModalClose) {
                        onModalClose();
                    }
                }, 2000);
            } else {
                setError('Error: No such user');
            }
        } catch (err) {
            setError('Error: No such user');
        }
    };

    return (
        <Modal show={show} onHide={handleClose} centered>
            <Modal.Header closeButton>
                <Modal.Title>User Role Selection</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {successMessage && <Alert variant="success">{successMessage}</Alert>}
                {error && <Alert variant="danger">{error}</Alert>}

                <h5>Users with Access:</h5>
                <ListGroup>
                    {userList.length > 0 ? (
                        userList.map((user, index) => (
                            <ListGroup.Item key={index}>
                                <strong>{user.userEmail}</strong> - {user.role}
                            </ListGroup.Item>
                        ))
                    ) : (
                        <ListGroup.Item>No users found</ListGroup.Item>
                    )}
                </ListGroup>

                <Form onSubmit={handleSubmit}>
                    <Form.Group>
                        <Form.Label>Select Access Mode:</Form.Label>
                        <div>
                            <Form.Check
                                type="radio"
                                label="Viewer"
                                name="role"
                                value="viewer"
                                checked={mode === 'viewer'}
                                onChange={() => setMode('viewer')}
                            />
                            <Form.Check
                                type="radio"
                                label="Editor"
                                name="role"
                                value="editor"
                                checked={mode === 'editor'}
                                onChange={() => setMode('editor')}
                            />
                        </div>
                    </Form.Group>

                    <Form.Group className="mt-3">
                        <Form.Label>User Email</Form.Label>
                        <Form.Control
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder="Enter user email"
                        />
                    </Form.Group>

                    <Modal.Footer>
                        <Button variant="secondary" onClick={handleClose}>Close</Button>
                        <Button variant="primary" type="submit">Submit</Button>
                    </Modal.Footer>
                </Form>
            </Modal.Body>
        </Modal>
    );
};

export default UserBudgetAccessModal;
