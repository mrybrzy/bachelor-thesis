import React, {useEffect, useState} from 'react';
import {Alert, Button, Col, Container, Row, Spinner} from 'react-bootstrap';
import {getRequest, getUser} from './Auth';
import ExpenseCreationModal from './modal/ExpenseCreationModal';
import ExpenseItemModal from './modal/ExpenseItemModal';
import {useNavigate} from "react-router-dom";

const BudgetListPage = () => {
    const [budgetList, setBudgetList] = useState([]);
    const [categories, setCategories] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [showAddModal, setShowAddModal] = useState(false);
    const [showShowModal, setShowShowModal] = useState(false);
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
                    return {
                        ...budget,
                        total: totalResponse,
                    };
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

    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : '';
    };

    const getCategoryColorAndEmoji = (categoryId) => {
        const category = categories.find((cat) => cat.categoryId === categoryId);
        return category
            ? {
                color: category.color,
                emoji: convertToEmoji(category.emojiUnicodeRepresentation) || '',
                name: category.name
            }
            : {color: '#F0F8FF', emoji: '❓', name: 'Unknown Category'};
    };

    const handleOpenAddExpenseModal = (budgetId) => {
        setSelectedBudgetId(budgetId);
        setShowAddModal(true);
    };

    const handleOpenShowExpenseModal = (budgetId) => {
        setSelectedBudgetId(budgetId);
        setShowShowModal(true);
    };

    const handleCloseModal = () => {
        setShowShowModal(false);
        setShowAddModal(false);
        setSelectedBudgetId(null);
    };

    const handleSaveExpense = (newExpense) => {
        console.log(`Saving expense for budgetId: ${selectedBudgetId}`, newExpense);
        window.location.reload();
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
                            const remainingOrOverText = isOverBudget ? Math.abs(remainingAmount) : remainingAmount;

                            return (
                                <Col key={budget.budgetId} xs={12} sm={6} md={3} className="mb-4">
                                    <div
                                        style={{
                                            backgroundColor: color,
                                            padding: '15px',
                                            borderRadius: '8px',
                                            boxShadow: '0 2px 10px rgba(0, 0, 0, 0.1)',
                                        }}
                                        className="d-flex flex-column align-items-center justify-content-center"

                                    >
                                        <h5>{budget.name} {emoji}</h5>
                                        <h5>{categoryName}</h5>
                                        <p><strong>Amount:</strong> ${budget.estimate}</p>
                                        <p><strong>Start
                                            Date:</strong> {new Date(budget.startDate)?.toLocaleDateString('en-GB', {
                                            day: '2-digit',
                                            month: '2-digit',
                                            year: '2-digit'
                                        })}</p>
                                        <p><strong>End
                                            Date:</strong> {new Date(budget.endDate)?.toLocaleDateString('en-GB', {
                                            day: '2-digit',
                                            month: '2-digit',
                                            year: '2-digit'
                                        })}</p>
                                        <p><strong>Total Spent:</strong> ${budget.total}</p>
                                        {isOverBudget ? (
                                            <p
                                                style={{
                                                    color: 'red',
                                                    fontWeight: 'bold',
                                                }}
                                            >
                                                <strong>Over:</strong> ${remainingOrOverText}
                                            </p>
                                        ) : (
                                            <p
                                                style={{
                                                    color: 'green',
                                                    fontWeight: 'bold',
                                                }}
                                            >
                                                <strong>To Go:</strong> ${remainingOrOverText}
                                            </p>
                                        )}
                                        <Row className="d-flex justify-content-between">
                                            <Col xs={6} className="mb-2">
                                                <Button
                                                    variant="primary"
                                                    onClick={() => handleOpenAddExpenseModal(budget.budgetId)}
                                                    className="w-100 d-flex align-items-center justify-content-center"
                                                    style={{height: '50px'}}
                                                >
                                                    Add Expense
                                                </Button>
                                            </Col>
                                            <Col xs={6} className="mb-2">
                                                <Button
                                                    variant="secondary"
                                                    onClick={() => handleOpenShowExpenseModal(budget.budgetId)}
                                                    className="w-100 d-flex align-items-center justify-content-center"
                                                    style={{height: '50px'}}
                                                >
                                                    Show Expenses
                                                </Button>
                                            </Col>
                                        </Row>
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

            <ExpenseItemModal
                show={showShowModal}
                handleClose={handleCloseModal}
                selectedBudgetId={selectedBudgetId}
            />
        </Container>
    );

};

export default BudgetListPage;
