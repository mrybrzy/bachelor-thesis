import React, {useCallback, useEffect, useState} from 'react';
import {Alert, Button, Card, Modal, Spinner} from 'react-bootstrap';
import {deleteRequest, displayErrorMessage, formatDate, getRequest} from '../authentication/Auth';
import TransactionLineChart from "../chart/TransactionLineChart";
import i18n from "../i18n";
import {useTranslation} from 'react-i18next';
import ConfirmDeleteModal from './ConfirmDeleteModal';

const TransactionItemModal = ({type, show, handleClose, selectedBudget}) => {
    const [transactions, setTransactions] = useState([]);
    const [loading, setLoading] = useState(false);
    const [transactionData, setTransactionData] = useState([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [reportErrorMessage, setReportErrorMessage] = useState("");
    const [showDeleteModal, setShowDeleteModal] = useState(false);
    const [transactionToDelete, setTransactionToDelete] = useState(null);

    const {t, ready} = useTranslation();

    const getLineChart = useCallback(async (budgetId) => {
        try {
            const response = await getRequest(`/api/report/line-chart/${budgetId}`);
            if (response.status === 200) {
                setTransactionData(response.data || []);
                setReportErrorMessage("");
            } else if (response?.error) {
                setReportErrorMessage(response.error);
                setTransactionData([]);
            }
        } catch (error) {
            setTransactionData(null);
        }
    }, []);

    useEffect(() => {
        const clear = displayErrorMessage(errorMessage, setErrorMessage);
        return clear;
    }, [errorMessage]);

    useEffect(() => {
        const clear = displayErrorMessage(reportErrorMessage, setReportErrorMessage);
        return clear;
    }, [reportErrorMessage]);

    const fetchTransactions = useCallback(async () => {
        setLoading(true);
        try {
            const response = await getRequest(`/api/transaction/${selectedBudget.budgetId}`);
            if (response.status === 200) {
                setTransactions(response.data || []);
            } else if (response?.error) {
                setErrorMessage(response.error);
            }
        } catch (err) {
            setTransactions([]);
        } finally {
            setLoading(false);
        }
    }, [selectedBudget?.budgetId]);

    useEffect(() => {
        if (!selectedBudget) return;
        fetchTransactions();
        getLineChart(selectedBudget.budgetId);
    }, [selectedBudget, type, getLineChart, fetchTransactions]);

    const handleDeleteTransaction = (transaction) => {
        setShowDeleteModal(true);
        setTransactionToDelete(transaction);
    };

    const confirmDeleteTransaction = async () => {
        if (!transactionToDelete) return;

        try {
            const response = await deleteRequest(`/api/transaction/${transactionToDelete.transactionId}`);
            if (response.status === 200) {
                setTransactions((prevTransactions) =>
                    prevTransactions.filter((transaction) => transaction.transactionId !== transactionToDelete.transactionId)
                );
                await fetchTransactions();
                await getLineChart(selectedBudget.budgetId);
            } else if (response?.error) {
                setErrorMessage(response.error);
            }
        } catch (error) {
            setErrorMessage(t('transaction.failedDelete'));
        }
        setShowDeleteModal(false);
        setTransactionToDelete(null);
    };

    if (!ready) return null;

    return (
        <>
            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>{t('transaction.transactions')}:</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    {reportErrorMessage ? (
                        <div className="w-100 px-3 pt-3">
                            <Alert variant="danger" className="w-100 mb-0">
                                {reportErrorMessage}
                            </Alert>
                        </div>
                    ) : (
                        <TransactionLineChart rawData={transactionData}/>
                    )}

                    {loading && <Spinner animation="border" variant="primary"/>}

                    {!loading && !errorMessage && (
                        <>
                            {transactions.length === 0 ? (
                                <Alert variant="info">{t('transaction.noTransactions')}</Alert>
                            ) : (
                                <div>
                                    {transactions.map((transaction) => (
                                        <Card
                                            key={transaction.transactionId || transaction.description || transaction.amount}
                                            className="mb-3 shadow-sm position-relative"
                                        >
                                            <Button
                                                variant="danger"
                                                size="sm"
                                                className="position-absolute top-0 end-0 m-2"
                                                onClick={() => handleDeleteTransaction(transaction)}
                                            >
                                                ✖
                                            </Button>

                                            <Card.Body>
                                                <Card.Title>
                                                    {transaction.description || t('transaction.noDescription')}
                                                </Card.Title>
                                                <Card.Text>
                                                    <strong>{t('transaction.amount')}:</strong> {transaction.amount}€ <br/>
                                                    <strong>{t('transaction.createdBy')}:</strong> {transaction.userEmail}<br/>
                                                    <strong>{t('transaction.createdOn')}:</strong> {formatDate(transaction.createdAt, i18n.language)}
                                                </Card.Text>
                                            </Card.Body>
                                        </Card>
                                    ))}
                                </div>
                            )}
                        </>
                    )}

                    {errorMessage && <Alert variant="danger">{errorMessage}</Alert>}
                </Modal.Body>

                <Modal.Footer>
                    <Button variant="secondary" onClick={handleClose}>{t('transaction.close')}</Button>
                </Modal.Footer>
            </Modal>
            <ConfirmDeleteModal
                show={showDeleteModal}
                onClose={() => setShowDeleteModal(false)}
                onConfirm={confirmDeleteTransaction}
                transaction={transactionToDelete}
                i18n={i18n}
            />
        </>
    );
};

export default TransactionItemModal;
