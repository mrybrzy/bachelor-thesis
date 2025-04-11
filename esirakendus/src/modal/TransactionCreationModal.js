import React, {useState} from 'react';
import {Alert, Button, Col, Form, Modal, Row} from 'react-bootstrap';
import {getUser, postRequest} from "../Auth";
import TransactionItemModal from "./TransactionItemModal";

const TransactionCreationModal = ({type, show, handleClose, selectedBudgetId, onModalClose}) => {
    const [amount, setAmount] = useState('');
    const [description, setDescription] = useState('');
    const [amountError, setAmountError] = useState('');
    const [showTransactionItemModal, setShowTransactionItemModal] = useState(false);
    const [error, setError] = useState(null);


    const handleAmountChange = (e) => {
        const value = e.target.value;
        if (value && parseFloat(value) > 99999999) {
            setAmountError('Amount cannot exceed 99,999,999.');
        } else {
            setAmountError('');
            setAmount(value);
        }
    };
    const handleSubmit = async () => {
        if (!amount || parseFloat(amount) <= 0) {
            alert('Amount must be greater than 0');
            return;
        }
        if (amountError) {
            alert('Please fix the errors before submitting.');
            return;
        }

        const newTransaction = {
            userEmail: await getUser(),
            budgetId: selectedBudgetId,
            amount: parseFloat(amount),
            description: description || '',
        };

        try {
            const response = await postRequest(`api/transaction`, newTransaction);

            if (!response) {
                throw new Error("No response received from the server");
            }

            console.log("Server Response:", response);

            if (response.status === 201) {
                setAmount('');
                setDescription('');
                setAmountError('');
                handleClose();
                if (onModalClose) {
                    onModalClose();
                }
            } else {
                setError(response.data?.message || "An unexpected error occurred");
            }
        } catch (error) {
            console.error("Error during request:", error);
            setError(error.message || "Something went wrong");
        }
    };


    return (
        <Modal show={show} onHide={handleClose}>
            <Modal.Header closeButton>
                {error && <Alert variant="danger">{error}</Alert>}
                <Row className="w-100">
                    <Col>
                        <Modal.Title>Create {type.charAt(0).toUpperCase() + type.slice(1)}</Modal.Title>
                    </Col>
                    <Col className="text-end">
                        <Button
                            variant="secondary"
                            onClick={() => setShowTransactionItemModal(true)}
                            className="w-100 d-flex align-items-center justify-content-center"
                            style={{height: '50px'}}
                        >
                            Show {type.charAt(0).toUpperCase() + type.slice(1)} Items
                        </Button>

                        <TransactionItemModal
                            type={type}
                            show={showTransactionItemModal}
                            handleClose={() => setShowTransactionItemModal(false)}
                            selectedBudgetId={selectedBudgetId}
                        />
                    </Col>
                </Row>
            </Modal.Header>
            <Modal.Body>
                <Form>
                    <Form.Group controlId="amount">
                        <Form.Label>Amount</Form.Label>
                        <Form.Control
                            type="number"
                            step="0.01"
                            value={amount}
                            onChange={handleAmountChange}
                            required
                        />
                        {amountError && <Alert variant="danger" className="mt-2">{amountError}</Alert>}
                    </Form.Group>
                    <Form.Group controlId="description" className="mt-3">
                        <Form.Label>Description (Optional)</Form.Label>
                        <Form.Control
                            type="text"
                            value={description}
                            onChange={(e) => setDescription(e.target.value)}
                        />
                        <Form.Text className="text-muted">
                            You can leave this field blank if there's no description.
                        </Form.Text>
                    </Form.Group>
                </Form>
            </Modal.Body>
            <Modal.Footer>
                <Button variant="secondary" onClick={handleClose}>Close</Button>
                <Button variant="primary" onClick={handleSubmit}>
                    Save {type.charAt(0).toUpperCase() + type.slice(1)}
                </Button>
            </Modal.Footer>
        </Modal>
    );
};

export default TransactionCreationModal;
