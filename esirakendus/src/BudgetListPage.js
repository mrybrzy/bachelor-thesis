import React, {useCallback, useEffect, useRef, useState} from 'react';
import {Alert, Button, Col, Container, ProgressBar, Row, Spinner} from 'react-bootstrap';
import {formatDate, getRequest, getUser} from './Auth';
import TransactionCreationModal from './modal/TransactionCreationModal';
import {useNavigate} from "react-router-dom";
import {ThreeDotsVertical} from 'react-bootstrap-icons';
import UserBudgetAccessModal from "./modal/UserBudgetAccessModal";

const BudgetListPage = ({type}) => {
    const [budgetList, setBudgetList] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [showAddModal, setShowAddModal] = useState(false);
    const [selectedBudgetId, setSelectedBudgetId] = useState(null);
    const navigate = useNavigate();
    const [showUserBudgetAccessModal, setShowUserBudgetAccessModal] = useState(false);

    const [maxCardHeight, setMaxCardHeight] = useState(0);
    const cardRefs = useRef([]);

    const fetchItems = useCallback(async () => {
        setLoading(true);
        try {
            const user = await getUser();
            const response = await getRequest(`/api/budget/${type}/author/${user}`);
            if (response.status === 200) {
                setBudgetList(response.data);
            }
        } catch (error) {
            setError("Error fetching budget items. Please try again later.");
        } finally {
            setLoading(false);
        }
    }, [type]);

    useEffect(() => {
        fetchItems();
    }, [fetchItems]);

    const handleOpenAddExpenseModal = (budgetId) => {
        setSelectedBudgetId(budgetId);
        setShowAddModal(true);
    };

    const handleCloseModal = () => {
        setShowAddModal(false);
        setSelectedBudgetId(null);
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
                    <Button
                        onClick={() => navigate(`/budget/create?type=${type}`)}
                    >
                        {type === "saving" ? "Create Saving Budget" : "Create Expense Budget"}
                    </Button>
                </div>

                {budgetList.length === 0 ? (
                    <Alert variant="info">No items in your budget list.</Alert>
                ) : (
                    <Row>
                        {budgetList.map((budget, index) => {
                            const progressPercentage = Math.min((budget.total / budget.estimate) * 100, 100);
                            const isOverBudget = budget.variance < 0;

                            return (
                                <Col key={budget.budgetId} xs={12} sm={4} md={6} lg={3} className="mb-4">
                                    <div
                                        ref={(el) => cardRefs.current[index] = el}
                                        style={{
                                            backgroundColor: budget.category.color,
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
                                        <div className="d-flex justify-content-between w-100">
                                            <h5>{budget.category.name} {String.fromCodePoint(parseInt(budget.category.emojiUnicodeRepresentation, 16))}</h5>
                                            <ThreeDotsVertical
                                                size={40}
                                                style={{
                                                    cursor: 'pointer',
                                                    padding: '10px',
                                                }}
                                                onClick={(e) => {
                                                    e.stopPropagation();
                                                    setSelectedBudgetId(budget.budgetId);
                                                    setShowUserBudgetAccessModal(true);
                                                }}
                                            />
                                        </div>
                                        {budget.description ? (
                                            <p><strong>Description :</strong> {budget.description}</p>
                                        ) : (
                                            <p></p>
                                        )}
                                        <p>{budget.budgetType}</p>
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
                                            {budget.variance < 0 ? (
                                                <p style={{color: 'red', fontWeight: 'bold'}}>
                                                    <strong>Over:</strong> {Math.abs(budget.variance).toFixed(2)}€
                                                </p>
                                            ) : (
                                                <p style={{color: 'green', fontWeight: 'bold'}}>
                                                    <strong>To Go:</strong> {budget.variance.toFixed(2)}€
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

            <TransactionCreationModal
                type={type}
                show={showAddModal}
                handleClose={handleCloseModal}
                handleSave={fetchItems}
                selectedBudgetId={selectedBudgetId}
            />
            <UserBudgetAccessModal show={showUserBudgetAccessModal}
                                   handleClose={() => setShowUserBudgetAccessModal(false)}
                                   selectedBudgetId={selectedBudgetId}
            />

        </Container>
    );
};

export default BudgetListPage;