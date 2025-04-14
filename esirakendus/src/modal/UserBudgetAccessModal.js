import React, {useEffect, useState} from 'react';
import {Alert, Button, Form, ListGroup, Modal} from 'react-bootstrap';
import {deleteRequest, displayErrorMessage, getRequest, postRequest} from '../Auth';

const UserBudgetAccessModal = ({show, selectedBudgetId, handleClose, onModalClose}) => {
    const [mode, setMode] = useState('viewer');
    const [email, setEmail] = useState('');
    const [successMessage, setSuccessMessage] = useState(null);
    const [userBudgetAccessList, setUserBudgetAccessList] = useState([]);
    const [errorMessage, setErrorMessage] = useState("");

    useEffect(() => {
        const clear = displayErrorMessage(errorMessage, setErrorMessage, true);
        return clear;
    }, [errorMessage]);
    useEffect(() => {
        if (show && selectedBudgetId) {
            const fetchUsers = async () => {

                const response = await getRequest(`/api/user-budget-access/users/${selectedBudgetId}`);
                if (response.status === 200) {
                    setUserBudgetAccessList(response.data);
                }
                if (response?.error) {
                    setErrorMessage(response.error);
                    return;
                }

            };
            fetchUsers();
        }
    }, [show, selectedBudgetId]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setSuccessMessage(null);


        const response = await postRequest('/api/user-budget-access', {
            budgetId: selectedBudgetId,
            userEmail: email,
            role: mode,
        });

        if (response.status === 201) {
            setSuccessMessage('User successfully added!');

            setTimeout(() => {
                handleClose();
                setToEmpty();
                if (onModalClose) {
                    onModalClose();
                }
            }, 2000);
        } else if (response?.error) {
            setErrorMessage(response.error);
            return;
        }
    };

    const setToEmpty = () => {
        setTimeout(() => {
            setEmail('');
            setMode('viewer');
            setSuccessMessage('');
        }, 5000);
    }
    const handleDelete = async (userBudgetAccessId) => {
        const response = await deleteRequest(`/api/user-budget-access/${userBudgetAccessId}`);
        if (response.status === 204) {
            setUserBudgetAccessList(userBudgetAccessList.filter((user) => user.userBudgetAccessId !== userBudgetAccessId));
            setSuccessMessage('User access deleted successfully');
            setTimeout(() => {
                if (onModalClose) {
                    onModalClose();
                }
            }, 2000);
        } else if (response?.error) {
            setErrorMessage(response.error);
            return;
        }
    };

    return (
        <Modal show={show} onHide={handleClose} centered>
            <Modal.Header closeB
                          utton>
                <Modal.Title>User Role Selection</Modal.Title>
            </Modal.Header>
            {errorMessage && (
                <div className="w-100 px-3 pt-3">
                    <Alert variant="danger" className="w-100 mb-0">
                        {errorMessage}
                    </Alert>
                </div>
            )}
            <Modal.Body>
                {successMessage && <Alert variant="success">{successMessage}</Alert>}
                <h5>Users with Access:</h5>
                <ListGroup>
                    {userBudgetAccessList.length > 0 ? (
                        userBudgetAccessList.map((user, index) => (
                            <ListGroup.Item key={index}>
                                <strong>{user.userEmail || "Unknown Email"}</strong> - {user.role}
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
