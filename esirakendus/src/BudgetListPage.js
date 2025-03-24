import React, {useEffect, useState} from 'react';
import {Alert, Button, Col, Container, Row, Spinner} from 'react-bootstrap';
import {formatDate, getRequest, getUser} from './Auth';
import ExpenseCreationModal from './modal/ExpenseCreationModal';
import {useNavigate} from "react-router-dom";

const BudgetListPage = () => {
    const [budgetList, setBudgetList] = useState([]);
    const [categories, setCategories] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [showAddModal, setShowAddModal] = useState(false);
    const [selectedBudgetId, setSelectedBudgetId] = useState(null);
    const navigate = useNavigate();

    useEffect(() => {
        fetchItems();
        fetchCategories();
    }, []);

    const fetchItems = async () => {
        setLoading(true);
        try {
            const user = await getUser();
            const response = await getRequest(`/api/budget/author/${user}`);
            const budgetsWithTotal = await Promise.all(
                response.map(async (budget) => {
                    const totalResponse = await getRequest(`/api/budget/total/${budget.budgetId}`);
                    return {...budget, total: totalResponse};
                })
            );
            setBudgetList(budgetsWithTotal);
            setError(null);
        } catch (error) {
            setError('Error fetching budget items. Please try again later.');
        } finally {
            setLoading(false);
        }
    };

    const fetchCategories = async () => {
        try {
            const response = await getRequest('/api/category');
            setCategories(response);
        } catch (error) {
            setError('Error fetching categories. Please try again later.');
        }
    };

    const getCategoryColorAndEmoji = (categoryId) => {
        const category = categories.find((cat) => cat.categoryId === categoryId);
        return category
            ? {
                color: category.color,
                emoji: String.fromCodePoint(parseInt(category.emojiUnicodeRepresentation, 16)) || '',
                name: category.name
            }
            : {color: '#F0F8FF', emoji: '❓', name: 'Unknown Category'};
    };

    const handleOpenAddExpenseModal = (budgetId) => {
        setSelectedBudgetId(budgetId);
        setShowAddModal(true);
    };

    const handleCloseModal = () => {
        setShowAddModal(false);
        setSelectedBudgetId(null);
    };

    if (loading) {
        return (
            <Container className="d-flex justify-content-center">
                <Spinner animation="border" variant="primary"/>
            </Container>
        );
    }

    if (error) {
        return <Alert variant="danger">{error}</Alert>;
    }
    const handleSaveExpense = (newExpense) => {
        console.log(`Saving expense for budgetId: ${selectedBudgetId}`, newExpense);
        fetchItems()
    };

    return (
        <Container>
            <div className="floating-container">
                <div className="d-flex justify-content-between align-items-center mb-4">
                    <h1>My Budget List</h1>
                    <Button onClick={() => navigate('/budget/create')}>Create Budget</Button>
                </div>

                {budgetList.length === 0 ? (
                    <Alert variant="info">No items in your budget list.</Alert>
                ) : (
                    <Row>
                        {budgetList.map((budget) => {
                            const {color, emoji, name: categoryName} = getCategoryColorAndEmoji(budget.categoryId);
                            const remainingAmount = budget.estimate - budget.total;
                            const isOverBudget = remainingAmount < 0;
                            const remainingOrOverText = Math.abs(remainingAmount).toFixed(2);

                            return (
                                <Col key={budget.budgetId} xs={12} sm={6} md={3} className="mb-4">
                                    <div
                                        style={{
                                            backgroundColor: color,
                                            padding: '15px',
                                            borderRadius: '8px',
                                            boxShadow: '0 2px 10px rgba(0, 0, 0, 0.1)',
                                            cursor: 'pointer',
                                        }}
                                        className="d-flex flex-column align-items-start justify-content-center"
                                        onClick={() => handleOpenAddExpenseModal(budget.budgetId)}
                                    >
                                        <h5>{categoryName} {emoji}</h5>
                                        <p><strong>Description :</strong> {budget.name} </p>
                                        <p><strong>Amount:</strong>{budget.estimate}€</p>
                                        <p><strong>Start Date: </strong>{formatDate(budget.startDate)}</p>
                                        <p><strong>End Date: </strong>{formatDate(budget.endDate)}</p>
                                        <p><strong>Total Spent:</strong> ${budget.total}</p>
                                        {isOverBudget ? (
                                            <p style={{color: 'red', fontWeight: 'bold'}}>
                                                <strong>Over:</strong> ${remainingOrOverText}
                                            </p>
                                        ) : (
                                            <p style={{color: 'green', fontWeight: 'bold'}}>
                                                <strong>To Go:</strong> ${remainingOrOverText}
                                            </p>
                                        )}
                                    </div>
                                </Col>
                            );
                        })}
                    </Row>
                )}
            </div>

            <ExpenseCreationModal
                show={showAddModal}
                handleClose={handleCloseModal}
                handleSave={handleSaveExpense}
                selectedBudgetId={selectedBudgetId}
            />
        </Container>
    );
};

export default BudgetListPage;
