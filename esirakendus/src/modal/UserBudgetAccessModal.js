import React, {useEffect, useState} from 'react';
import {Alert, Button, Form, ListGroup, Modal} from 'react-bootstrap';
import {deleteRequest, getRequest, getUser, postRequest} from '../Auth';

const UserBudgetAccessModal = ({show, selectedBudgetId, handleClose, onModalClose}) => {
    const [mode, setMode] = useState('viewer');
    const [email, setEmail] = useState('');
    const [error, setError] = useState(null);
    const [successMessage, setSuccessMessage] = useState(null);
    const [userBudgetAccessList, setUserBudgetAccessList] = useState([]);

    useEffect(() => {
        if (show && selectedBudgetId) {
            const fetchUsers = async () => {
                try {
                    const response = await getRequest(`/api/user-budget-access/users/${selectedBudgetId}`);
                    if (response.status === 200) {
                        setUserBudgetAccessList(response.data);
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

        const userExists = userBudgetAccessList.some(user => user.userEmail === email);
        if (userExists) {
            setError("Error: User already added.");
            return;
        }


        try {
            const response = await postRequest('/api/user-budget-access', {
                budgetId: selectedBudgetId,
                userEmail: email,
                role: mode,
            });

            if (response.status === 201) {
                setSuccessMessage('Request successfully sent!');

                setUserBudgetAccessList(prevList => [
                    ...prevList,
                    {userEmail: email, role: mode}
                ]);

                setTimeout(() => {
                    handleClose();
                    setEmail('');
                    setError('');
                    setMode('viewer');
                    setSuccessMessage('');
                    if (onModalClose) {
                        onModalClose();
                    }
                }, 2000);
            } else {
                setError('Error: No such user');
                const user = await getUser();
            }
        } catch (err) {
            setError('Error: No such user');
            const user = await getUser();
            if (user === email) {
                setError("User is author.")
            }
        }
    };

    const handleDelete = async (userBudgetAccessId) => {
        try {
            const response = await deleteRequest(`/api/user-budget-access/${userBudgetAccessId}`);
            console.log(response)
            if (response.status === 204) {
                setUserBudgetAccessList(userBudgetAccessList.filter((user) => user.userBudgetAccessId !== userBudgetAccessId));
                setSuccessMessage('User access deleted successfully');
                setTimeout(() => {
                    if (onModalClose) {
                        onModalClose();
                    }
                }, 2000);
            } else {
                setError('Error deleting user access');
            }
        } catch (err) {
            setError('Error deleting user access');
        }
    };

    return (
        <Modal show={show} onHide={handleClose} centered>
            <Modal.Header closeB
                          utton>
                <Modal.Title>User Role Selection</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {successMessage && <Alert variant="success">{successMessage}</Alert>}
                {error && <Alert variant="danger">{error}</Alert>}

                <h5>Users with Access:</h5>
                <ListGroup>
                    {userBudgetAccessList.length > 0 ? (
                        userBudgetAccessList.map((user, index) => (
                            <ListGroup.Item key={index}>
                                <strong>{user.userEmail}</strong> - {user.role}
                                <Button
                                    variant="danger"
                                    size="sm"
                                    className="float-end"
                                    onClick={() => handleDelete(user.userBudgetAccessId)}
                                    aria-label="Delete"
                                >
                                    ✖
                                </Button>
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
