import React, {useCallback, useEffect, useRef, useState} from 'react';
import {Alert, Button, Container, Row, Spinner} from 'react-bootstrap';
import {getRequest, getUser} from './Auth';
import TransactionCreationModal from './modal/TransactionCreationModal';
import {useNavigate} from "react-router-dom";
import BudgetCard from "./BudgetCard";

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
                            return (
                                <BudgetCard
                                    key={budget.budgetId}
                                    budget={budget}
                                    onClick={handleOpenAddExpenseModal}
                                    cardRef={(el) => (cardRefs.current[index] = el)}
                                    maxCardHeight={maxCardHeight}
                                />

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
