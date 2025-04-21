import React, {useEffect, useState} from 'react';
import {Alert, Button, Col, Form, Modal, Row} from 'react-bootstrap';
import {useTranslation} from 'react-i18next';
import {displayErrorMessage, getUser, postRequest} from "../authentication/Auth";
import TransactionItemModal from "./TransactionItemModal";

const TransactionCreationModal = ({type, show, handleClose, selectedBudget, onModalClose}) => {
    const {t, ready} = useTranslation();
    const [amount, setAmount] = useState('');
    const [description, setDescription] = useState('');
    const [amountError, setAmountError] = useState('');
    const [showTransactionItemModal, setShowTransactionItemModal] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");

    useEffect(() => {
        const clear = displayErrorMessage(errorMessage, setErrorMessage);
        return clear;
    }, [errorMessage]);
    if (!ready) return null;

    const handleAmountChange = (e) => {
        const value = e.target.value;
        setAmountError('');
        setAmount(value);
    };

    const handleKeyDown = (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            handleSubmit();
        }
    };
    const translatedType = t(`budget.${type}`)

    const handleSubmit = async () => {
        const newTransaction = {
            userEmail: await getUser(),
            budgetId: selectedBudget.budgetId,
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
                            <Modal.Title>{t('transactionModal.createTitle', translatedType)}</Modal.Title>
                        </Col>
                        <Col className="text-end">
                            <Button
                                variant="secondary"
                                onClick={() => setShowTransactionItemModal(true)}
                                className="w-100 d-flex align-items-center justify-content-center"
                                style={{height: '50px'}}
                            >
                                {t('transactionModal.showItemsButton')}
                            </Button>

                            <TransactionItemModal
                                type={type}
                                show={showTransactionItemModal}
                                handleClose={() => {
                                    setShowTransactionItemModal(false);
                                    if (onModalClose) onModalClose();
                                }}
                                selectedBudget={selectedBudget}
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
                <Form onKeyDown={handleKeyDown}>
                    <Form.Group controlId="amount">
                        <Form.Label>{t('transactionModal.amountLabel')} €</Form.Label>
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
                        <Form.Label>{t('transactionModal.descriptionLabel')}</Form.Label>
                        <Form.Control
                            type="text"
                            value={description}
                            onChange={(e) => setDescription(e.target.value)}
                        />
                        <Form.Text className="text-muted">
                            {t('transactionModal.descriptionHint')}
                        </Form.Text>
                    </Form.Group>
                </Form>
            </Modal.Body>
            <Modal.Footer>
                <Button variant="secondary" onClick={handleClose}>{t('transactionModal.closeButton')}</Button>
                <Button variant="primary" onClick={handleSubmit}>
                    {t('transactionModal.saveButton')}
                </Button>
            </Modal.Footer>
        </Modal>
    );
};

export default TransactionCreationModal;
