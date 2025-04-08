import React, { useEffect, useRef, useState, useCallback } from 'react';
import { Alert, Button, Container, Form, Row, Spinner } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import BudgetCard from './BudgetCard';
import SearchBar from './SearchBar';
import { getRequest, getUser } from "./Auth";

const BudgetListPage = ({ type }) => {
    const [budgetList, setBudgetList] = useState([]);
    const [budgetAccessList, setBudgetAccessList] = useState([]);
    const [showAccessBudgets, setShowAccessBudgets] = useState(() => {
        const savedState = localStorage.getItem('showAccessBudgets');
        return savedState ? JSON.parse(savedState) : false;
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const navigate = useNavigate();

    const [maxCardHeight, setMaxCardHeight] = useState(0);
    const cardRefs = useRef([]);

    const [searchParams, setSearchParams] = useState({
        categoryId: '',
        startDate: '',
        endDate: '',
    });

    const [isSearchInitialized, setIsSearchInitialized] = useState(false);

    const fetchBudgets = async () => {
        setLoading(true);
        try {
            const { categoryId, startDate, endDate } = searchParams;
            const params = new URLSearchParams();
            params.append("budgetType", type);
            if (categoryId) params.append("categoryId", categoryId);
            if (startDate) params.append("startDate", startDate);
            if (endDate) params.append("endDate", endDate);

            const url = `/api/search?${params.toString()}`;
            const response = await getRequest(url);
            setBudgetList(response.data);
        } catch (error) {
            setError("Error fetching budgets. Please try again later.");
        } finally {
            setLoading(false);
        }
    };

    const fetchBudgetAccessItems = useCallback(async () => {
        setLoading(true);
        try {
            const user = await getUser();
            const response = await getRequest(`/api/user-budget-access/${type}/${user}`);
            if (response.status === 200) {
                setBudgetAccessList(response.data);
            }
        } catch (error) {
            setError("Error fetching budget access items. Please try again later.");
        } finally {
            setLoading(false);
        }
    }, [type]);

    useEffect(() => {
        if (isSearchInitialized) {
            fetchBudgets();
        }
    }, [isSearchInitialized, searchParams, showAccessBudgets]);

    useEffect(() => {
        const cardHeights = cardRefs.current.map(ref => ref?.clientHeight || 0);
        setMaxCardHeight(Math.max(...cardHeights));
    }, [budgetList]);

    useEffect(() => {
        if (showAccessBudgets) {
            fetchBudgetAccessItems();
        } else {
            setBudgetAccessList([]);
        }
    }, [showAccessBudgets, fetchBudgetAccessItems]);

    useEffect(() => {
        localStorage.setItem('showAccessBudgets', JSON.stringify(showAccessBudgets));
    }, [showAccessBudgets]);

    const handleModalClose = () => {
        fetchBudgets();
    };

    const handleSearchParamsChange = (newParams) => {
        setSearchParams(newParams);
        setIsSearchInitialized(true);
    };

    if (loading) {
        return (
            <Container className="d-flex justify-content-center">
                <Spinner animation="border" variant="primary" />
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
                    <Button onClick={() => navigate(`/budget/create?type=${type}`)}>
                        {type === "saving" ? "Create Saving Budget" : "Create Expense Budget"}
                    </Button>
                </div>

                <Form.Check
                    type="checkbox"
                    label="Budgets with Access"
                    checked={showAccessBudgets}
                    onChange={(e) => setShowAccessBudgets(e.target.checked)}
                />
                <SearchBar
                    onSearch={handleSearchParamsChange}
                    setBudgets={setBudgetList}
                    type={type}
                />
                <div className="d-flex flex-column flex-md-row">
                    <div style={{ flex: 1, paddingRight: showAccessBudgets ? '15px' : '0' }}>
                        <h2>Your Budgets</h2>
                        {budgetList.length === 0 ? (
                            <Alert variant="info">No items in your budget list.</Alert>
                        ) : (
                            <Row>
                                {budgetList.map((budget, index) => (
                                    <BudgetCard
                                        key={budget.budgetId}
                                        budget={budget}
                                        cardRef={(el) => (cardRefs.current[index] = el)}
                                        maxCardHeight={maxCardHeight}
                                        onModalClose={handleModalClose}
                                    />
                                ))}
                            </Row>
                        )}
                    </div>
                    {showAccessBudgets && (
                        <div style={{ flex: 1, paddingLeft: '15px' }}>
                            <h2>Budgets with Access</h2>
                            {budgetAccessList.length > 0 ? (
                                <Row>
                                    {budgetAccessList.map((budget, index) => (
                                        <BudgetCard
                                            key={budget.budgetId}
                                            budget={budget}
                                            cardRef={(el) => (cardRefs.current[index] = el)}
                                            maxCardHeight={maxCardHeight}
                                            onModalClose={handleModalClose}
                                        />
                                    ))}
                                </Row>
                            ) : (
                                <Alert variant="info">You don't have access to any budgets.</Alert>
                            )}
                        </div>
                    )}
                </div>
            </div>
        </Container>
    );
};

export default BudgetListPage;
