import React, {useEffect, useState} from 'react';
import {Alert, Button, Col, Form, Modal, Row} from 'react-bootstrap';
import {displayErrorMessage, getUser, postRequest} from "../Auth";
import TransactionItemModal from "./TransactionItemModal";

const TransactionCreationModal = ({type, show, handleClose, selectedBudgetId, onModalClose}) => {
    const [amount, setAmount] = useState('');
    const [description, setDescription] = useState('');
    const [amountError, setAmountError] = useState('');
    const [showTransactionItemModal, setShowTransactionItemModal] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");

    useEffect(() => {
        const clear = displayErrorMessage(errorMessage, setErrorMessage);
        return clear;
    }, [errorMessage]);


    const handleAmountChange = (e) => {
        const value = e.target.value;
        setAmountError('');
        setAmount(value);
    };

    const handleSubmit = async () => {
        const newTransaction = {
            userEmail: await getUser(),
            budgetId: selectedBudgetId,
            amount: parseFloat(amount),
            description: description || '',
        };

        const response = await postRequest(`api/transaction`, newTransaction);

        if (response.status === 201) {
            setAmount('');
            setDescription('');
            setAmountError('');
            handleClose();
            if (onModalClose) {
                onModalClose();
            }
        } else if (response?.error) {
            setErrorMessage(response.error);
            return;
        }
    };

    return (
        <Modal show={show} onHide={handleClose}>
            <Modal.Header closeButton>
                <Col>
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
                </Col>
            </Modal.Header>
            {errorMessage && (
                <div className="w-100 px-3 pt-3">
                    <Alert variant="danger" className="w-100 mb-0">
                        {errorMessage}
                    </Alert>
                </div>
            )}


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
