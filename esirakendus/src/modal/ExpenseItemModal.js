import React, {useEffect, useState} from 'react';
import {Alert, Button, Card, Modal, Spinner} from 'react-bootstrap';
import {getRequest} from '../Auth';

const ExpenseItemModal = ({show, handleClose, selectedBudgetId}) => {
    const [expenses, setExpenses] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [budgetDetails, setBudgetDetails] = useState(null);

    const getBudgetById = async (budgetId) => {
        try {
            const response = await getRequest(`/api/budget/${budgetId}`);
            setBudgetDetails(response || {});
        } catch (error) {
            console.error(`Error fetching budget with ID ${budgetId}:`, error);
            setBudgetDetails(null);
        }
    };

    useEffect(() => {
        if (!selectedBudgetId) return;

        const fetchExpenses = async () => {
            setLoading(true);
            setError(null);

            try {
                const response = await getRequest(`/api/expense/${selectedBudgetId}`);
                setExpenses(response || []);
            } catch (err) {
                setError('Failed to fetch expenses.');
                setExpenses([]);
            } finally {
                setLoading(false);
            }
        };

        getBudgetById(selectedBudgetId);
        fetchExpenses();
    }, [selectedBudgetId]);

    return (
        <Modal show={show} onHide={handleClose}>
            <Modal.Header closeButton>
                <Modal.Title>Expenses for Budget {budgetDetails?.name || "Unknown Budget"}</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {loading && <Spinner animation="border" variant="primary"/>}
                {error && <Alert variant="danger">{error}</Alert>}
                {!loading && !error && (
                    <>
                        {expenses.length === 0 ? (
                            <Alert variant="info">No expenses found.</Alert>
                        ) : (
                            <div>
                                {expenses.map((expense) => (
                                    <Card key={expense.expense_id || expense.description || expense.amount}
                                          className="mb-3 shadow-sm">

                                        <Card.Body>
                                            <Card.Title>{expense.description || "No Description"}</Card.Title>
                                            <Card.Text>
                                                <strong>Amount:</strong> ${expense.amount} <br/>
                                                <strong>Created
                                                    On:</strong> {new Date(expense.createdAt)?.toLocaleDateString('en-GB', {
                                                day: '2-digit',
                                                month: '2-digit',
                                                year: '2-digit'
                                            })}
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

export default ExpenseItemModal;
