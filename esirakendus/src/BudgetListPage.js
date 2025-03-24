import React, {useEffect, useRef, useState} from 'react';
import {Alert, Button, Col, Container, ProgressBar, Row, Spinner} from 'react-bootstrap';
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

    const [maxCardHeight, setMaxCardHeight] = useState(0);
    const cardRefs = useRef([]);

    useEffect(() => {
        fetchItems();
        fetchCategories();
    }, []);

    const fetchItems = async () => {
        setLoading(true);
        try {
            const user = await getUser();
            const response = await getRequest(`/api/budget/author/${user}`);
            if (response.status === 200) {
                const budgetsWithTotal = await Promise.all(
                    response.data.map(async (budget) => {
                        const totalResponse = await getRequest(`/api/budget/total/${budget.budgetId}`);
                        if (totalResponse.status === 200) {
                            return {...budget, total: totalResponse.data};
                        }
                    })
                );
                setBudgetList(budgetsWithTotal);
                setError(null);
            }
        } catch (error) {
            setError('Error fetching budget items. Please try again later.');
        } finally {
            setLoading(false);
        }
    };

    const fetchCategories = async () => {
        try {
            const response = await getRequest('/api/category');
            if (response.status === 200) {
                setCategories(response.data);
            }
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

    const handleSaveExpense = (newExpense) => {
        console.log(`Saving expense for budgetId: ${selectedBudgetId}`, newExpense);
        fetchItems();
    };

    useEffect(() => {
        const cardHeights = cardRefs.current.map(ref => ref?.clientHeight || 0);
        setMaxCardHeight(Math.max(...cardHeights));
    }, [budgetList]);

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
                        {budgetList.map((budget, index) => {
                            const {color, emoji, name: categoryName} = getCategoryColorAndEmoji(budget.categoryId);
                            const remainingAmount = budget.estimate - budget.total;
                            const progressPercentage = Math.min((budget.total / budget.estimate) * 100, 100);
                            const isOverBudget = budget.total > budget.estimate;

                            return (
                                <Col key={budget.budgetId} xs={12} sm={4} md={6} lg={3} className="mb-4">
                                    <div
                                        ref={(el) => cardRefs.current[index] = el}
                                        style={{
                                            backgroundColor: color,
                                            padding: '15px',
                                            borderRadius: '8px',
                                            boxShadow: '0 2px 10px rgba(0, 0, 0, 0.1)',
                                            cursor: 'pointer',
                                            position: 'relative',
                                            height: `${maxCardHeight}px`,
                                        }}
                                        className="d-flex flex-column align-items-start justify-content-center"
                                        onClick={() => handleOpenAddExpenseModal(budget.budgetId)}
                                    >
                                        <h5>{categoryName} {emoji}</h5>
                                        {budget.description ? (
                                            <p><strong>Description :</strong> {budget.description}</p>
                                        ) : (
                                            <p></p>
                                        )}
                                        <p>
                                            <strong></strong>{formatDate(budget.startDate)} - {formatDate(budget.endDate)}
                                        </p>

                                        <div style={{width: '100%', marginBottom: '10px', position: 'relative'}}>
                                            <ProgressBar
                                                now={progressPercentage}
                                                variant={isOverBudget ? "danger" : "success"}
                                                style={{height: '20px', borderRadius: '5px'}}
                                            />
                                            <div
                                                style={{
                                                    position: 'absolute',
                                                    top: '50%',
                                                    left: '50%',
                                                    transform: 'translate(-50%, -50%)',
                                                    fontWeight: 'bold',
                                                    color: isOverBudget ? 'white' : 'black'
                                                }}
                                            >
                                                {budget.total.toFixed(2)}€
                                            </div>
                                        </div>

                                        <div style={{textAlign: 'center'}}>
                                            {remainingAmount < 0 ? (
                                                <p style={{color: 'red', fontWeight: 'bold'}}>
                                                    <strong>Over:</strong> {Math.abs(remainingAmount).toFixed(2)}€
                                                </p>
                                            ) : (
                                                <p style={{color: 'green', fontWeight: 'bold'}}>
                                                    <strong>To Go:</strong> {remainingAmount.toFixed(2)}€
                                                </p>
                                            )}
                                        </div>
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
