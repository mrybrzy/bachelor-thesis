import React, {useCallback, useEffect, useState} from 'react';
import {Alert, Button, Card, Modal, Spinner} from 'react-bootstrap';
import {formatDate, getRequest} from '../Auth';
import TransactionLineChart from "../TransactionLineChart";

const TransactionItemModal = ({type, show, handleClose, selectedBudgetId}) => {
    const [transactions, setTransactions] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [budgetDetails, setBudgetDetails] = useState(null);
    const [transactionData, setTransactionData] = useState([])

    const getBudgetById = async (budgetId) => {
        try {
            const response = await getRequest(`/api/budget/${budgetId}`);
            if (response.status === 200) {
                setBudgetDetails(response.data || {});
            }
        } catch (error) {
            console.error(`Error fetching budget with ID ${budgetId}:`, error);
            setBudgetDetails(null);
        }
    };

    const getLineChart = useCallback(async (budgetId) => {
        try {
            const response = await getRequest(`/api/report/line-chart/${budgetId}/${type}`);
            if (response.status === 200) {
                console.log(response.data)
                setTransactionData(response.data)
            }
        } catch (error) {
            console.error(`Error fetching budget with ID ${budgetId}:`, error);
            setBudgetDetails(null);
        }
    }, [type]);

    useEffect(() => {
        if (!selectedBudgetId) return;

        const fetchTransactions = async () => {
            setLoading(true);
            setError(null);

            try {
                const response = await getRequest(`/api/transaction/${selectedBudgetId}`);
                if (response.status === 200) {
                    setTransactions(response.data || []);
                }
            } catch (err) {
                setError('Failed to fetch transactions.');
                setTransactions([]);
            } finally {
                setLoading(false);
            }
        };

        getBudgetById(selectedBudgetId);
        fetchTransactions();
        getLineChart(selectedBudgetId)
    }, [selectedBudgetId, type, getLineChart]);


    return (
        <Modal show={show} onHide={handleClose}>
            <TransactionLineChart rawData={transactionData}/>
            <Modal.Header closeButton>
                <Modal.Title>Transactions for Budget {budgetDetails?.name || "Unknown Budget"}</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {loading && <Spinner animation="border" variant="primary"/>}
                {error && <Alert variant="danger">{error}</Alert>}
                {!loading && !error && (
                    <>
                        {transactions.length === 0 ? (
                            <Alert variant="info">No transactions found.</Alert>
                        ) : (
                            <div>
                                {transactions.map((transaction) => (
                                    <Card
                                        key={transaction.transactionId || transaction.description || transaction.amount}
                                        className="mb-3 shadow-sm">

                                        <Card.Body>
                                            <Card.Title>{transaction.description || "No Description"}</Card.Title>
                                            <Card.Text>
                                                <strong>Amount:</strong> {transaction.amount}€ <br/>
                                                <strong>Created
                                                    On:</strong> {formatDate(transaction.createdAt)}
                                            </Card.Text>
                                        </Card.Body>
                                    </Card>
                                ))}
                            </div>
                        )}
                    </>
                )}
            </Modal.Body>
            <Modal.Footer>
                <Button variant="secondary" onClick={handleClose}>Close</Button>
            </Modal.Footer>
        </Modal>

    );
};

export default TransactionItemModal;
