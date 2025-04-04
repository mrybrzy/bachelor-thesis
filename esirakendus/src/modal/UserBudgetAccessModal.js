import React, {useState} from 'react';
import {Alert, Button, Form, Modal} from 'react-bootstrap';
import {postRequest} from '../Auth';

const UserBudgetAccessModal = ({show, selectedBudgetId, handleClose}) => {
    const [mode, setMode] = useState('viewer');
    const [email, setEmail] = useState('');
    const [error, setError] = useState(null);
    const [successMessage, setSuccessMessage] = useState(null);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError(null);
        setSuccessMessage(null);
        console.log("budget id", selectedBudgetId);

        try {
            const response = await postRequest('/api/user-budget-access',
                {
                    budgetId: selectedBudgetId,
                    userEmail: email,
                    role: mode
                });

            if (response.status === 201) {
                setSuccessMessage('Request successfully sent!');
                setTimeout(() => {
                    handleClose();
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
                </Form>
            </Modal.Body>

            <Modal.Footer>
                <Button variant="secondary" onClick={handleClose}>Close</Button>
                <Button variant="primary" type="submit"
                        onClick={handleSubmit}>Submit</Button>
            </Modal.Footer>
        </Modal>
    );
};

export default UserBudgetAccessModal;
