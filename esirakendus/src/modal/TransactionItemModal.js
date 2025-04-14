import React, {useCallback, useEffect, useState} from 'react';
import {Alert, Button, Card, Modal, Spinner} from 'react-bootstrap';
import {displayErrorMessage, formatDate, getRequest} from '../Auth';
import TransactionLineChart from "../chart/TransactionLineChart";

const TransactionItemModal = ({type, show, handleClose, selectedBudgetId}) => {
    const [transactions, setTransactions] = useState([]);
    const [loading, setLoading] = useState(false);
    const [transactionData, setTransactionData] = useState([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [reportErrorMessage, setReportErrorMessage] = useState("");

    const getLineChart = useCallback(async (budgetId) => {
        try {
            const response = await getRequest(`/api/report/line-chart/${budgetId}`);
            if (response.status === 200) {
                setTransactionData(response.data || []);
                setReportErrorMessage("");
            } else if (response?.error) {
                setReportErrorMessage(response.error);
                setTransactionData([])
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

    useEffect(() => {
        if (!selectedBudgetId) return;

        const fetchTransactions = async () => {
            setLoading(true);
            try {
                const response = await getRequest(`/api/transaction/${selectedBudgetId}`);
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
        };
        fetchTransactions();
        getLineChart(selectedBudgetId);

    }, [selectedBudgetId, type, getLineChart]);

    return (
        <Modal show={show} onHide={handleClose}>
            {reportErrorMessage ? (
                <div className="w-100 px-3 pt-3">
                    <Alert variant="danger" className="w-100 mb-0">
                        {reportErrorMessage}
                    </Alert>
                </div>
            ) : (
                <TransactionLineChart rawData={transactionData}/>
            )}

            <Modal.Header closeButton>
                <Modal.Title>Transactions: </Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {loading && <Spinner animation="border" variant="primary"/>}
                {!loading && !errorMessage && (
                    <>
                        {transactions.length === 0 ? (
                            <Alert variant="info">No transactions found.</Alert>
                        ) : (
                            <div>
                                {transactions.map((transaction) => (
                                    <Card
                                        key={transaction.transactionId || transaction.description || transaction.amount}
                                        className="mb-3 shadow-sm"
                                    >
                                        <Card.Body>
                                            <Card.Title>{transaction.description || "No Description"}</Card.Title>
                                            <Card.Text>
                                                <strong>Amount:</strong> {transaction.amount}€ <br/>
                                                <strong>Created By:</strong> {transaction.userEmail}<br/>
                                                <strong>Created On:</strong> {formatDate(transaction.createdAt)}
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
                <Button variant="secondary" onClick={handleClose}>Close</Button>
            </Modal.Footer>
        </Modal>
    );
};

export default TransactionItemModal;
