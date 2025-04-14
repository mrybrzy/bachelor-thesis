import React, {useCallback, useEffect, useRef, useState} from 'react';
import {Alert, Button, Container, Form, Row, Spinner} from 'react-bootstrap';
import {displayErrorMessage, getRequest} from './Auth';
import {useNavigate} from "react-router-dom";
import BudgetCard from "./BudgetCard";
import SearchBar from "./SearchBar";

const BudgetListPage = ({type}) => {
    const [budgetErrorMessage, setBudgetErrorMessage] = useState("");
    const [budgetAccessErrorMessage, setBudgetAccessErrorMessage] = useState("");
    const [budgetList, setBudgetList] = useState([]);
    const [budgetAccessList, setBudgetAccessList] = useState([]);
    const [showAccessBudgets, setShowAccessBudgets] = useState(() => {
        const savedState = localStorage.getItem('showAccessBudgets');
        return savedState ? JSON.parse(savedState) : false;
    });

    const [loading, setLoading] = useState(true);
    const [startDate] = useState(() => {
        const date = new Date();
        date.setDate(1);
        return date.toISOString().split("T")[0];
    });

    const [endDate] = useState(() => {
        const date = new Date();
        date.setMonth(date.getMonth() + 1);
        date.setDate(0);
        return date.toISOString().split("T")[0];
    });

    const [searchParams, setSearchParams] = useState({
        categoryId: '',
        startDate,
        endDate
    });

    const [maxCardHeight, setMaxCardHeight] = useState(0);
    const cardRefs = useRef([]);
    const navigate = useNavigate();

    const fetchBudgets = useCallback(async () => {
        setLoading(true);
        try {
            const {categoryId, startDate, endDate} = searchParams;
            const params = new URLSearchParams();
            params.append("budgetType", type);
            if (categoryId) params.append("categoryId", categoryId);
            if (startDate) params.append("startDate", startDate);
            if (endDate) params.append("endDate", endDate);

            const url = `/api/search?${params.toString()}`;
            const response = await getRequest(url);
            if (response.status === 200) {
                setBudgetList(response.data);
                setBudgetErrorMessage("");
            } else if (response?.error) {
                setBudgetErrorMessage(response.error);
                setBudgetList([]);
            }
        } catch (err) {
            setBudgetList([]);
        } finally {
            setLoading(false);
        }
    }, [searchParams, type]);

    const fetchBudgetAccessItems = useCallback(async () => {
        setLoading(true);
        try {
            const {categoryId, startDate, endDate} = searchParams;
            const params = new URLSearchParams();
            params.append("budgetType", type);
            if (categoryId) params.append("categoryId", categoryId);
            if (startDate) params.append("startDate", startDate);
            if (endDate) params.append("endDate", endDate);

            const url = `/api/search/user-budget-access?${params.toString()}`;
            const response = await getRequest(url);

            if (response.status === 200) {
                setBudgetAccessList(response.data);
                setBudgetAccessErrorMessage("");
            } else if (response?.error) {
                setBudgetAccessErrorMessage(response.error);
                setBudgetAccessList([]);
            }
        } catch (err) {
            setBudgetAccessList([]);
        } finally {
            setLoading(false);
        }
    }, [type, searchParams]);

    useEffect(() => {
        const clear = displayErrorMessage(budgetErrorMessage, setBudgetErrorMessage);
        return clear;
    }, [budgetErrorMessage]);

    useEffect(() => {
        const clear = displayErrorMessage(budgetAccessErrorMessage, setBudgetAccessErrorMessage);
        return clear;
    }, [budgetAccessErrorMessage]);

    useEffect(() => {
        fetchBudgets();
    }, [fetchBudgets, searchParams]);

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

    const handleModalClose = () => {
        fetchBudgets();
        fetchBudgetAccessItems();
    };

    const handleSearchParamsChange = (newParams) => {
        setSearchParams(newParams);
    };

    if (loading) {
        return (
            <Container className="d-flex justify-content-center">
                <Spinner animation="border" variant="primary"/>
            </Container>
        );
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
                    onChange={(e) => {
                        const checked = e.target.checked;
                        setShowAccessBudgets(checked);
                        localStorage.setItem('showAccessBudgets', JSON.stringify(checked));
                    }}
                />

                <SearchBar
                    onSearch={handleSearchParamsChange}
                    currentParams={searchParams}
                    category={true}
                    dates={true}
                />

                <div className="d-flex flex-column flex-md-row">
                    <div style={{flex: 1, paddingRight: showAccessBudgets ? '15px' : '0'}}>
                        <h2>Your Budgets</h2>
                        {budgetErrorMessage ? (
                            <div className="w-100 px-3 pt-3">
                                <Alert variant="danger" className="w-100 mb-0">
                                    {budgetErrorMessage}
                                </Alert>
                            </div>
                        ) : budgetList.length === 0 ? (
                            <div className="w-100 px-3 pt-3">
                                <Alert variant="info">No items in your budget list.</Alert>
                            </div>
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
                        <div style={{flex: 1, paddingLeft: '15px'}}>
                            <h2>Budgets with Access</h2>
                            <div style={{flex: 1, paddingLeft: '15px'}}>
                                {budgetAccessErrorMessage ? (
                                    <div className="w-100 px-3 pt-3">
                                        <Alert variant="danger" className="w-100 mb-0">
                                            {budgetAccessErrorMessage}
                                        </Alert>
                                    </div>) : budgetAccessList.length === 0 ? (
                                    <div className="w-100 px-3 pt-3">
                                        <Alert variant="info">You don't have access to any budgets.</Alert>
                                    </div>
                                ) : (
                                    <Row>
                                        {budgetAccessList.map((budget, index) => (
                                            <BudgetCard
                                                key={budget.budgetId}
                                                budget={budget}
                                                cardRef={(el) => (cardRefs.current[index + budgetList.length] = el)}
                                                maxCardHeight={maxCardHeight}
                                                onModalClose={handleModalClose}
                                            />
                                        ))}
                                    </Row>)}
                            </div>


                        </div>
                    )}
                </div>
            </div>
        </Container>
    );
};

export default BudgetListPage;
