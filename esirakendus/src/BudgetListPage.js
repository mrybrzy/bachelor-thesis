import React, {useEffect, useState} from 'react';
import {Alert, Col, Container, Row, Spinner} from 'react-bootstrap';
import axios from 'axios';

const BudgetListPage = () => {
    const [budgetList, setBudgetList] = useState([]);
    const [categories, setCategories] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const token = localStorage.getItem("token");
    const username = localStorage.getItem("username");

    const fetchItems = async () => {
        setLoading(true);
        try {
            const response = await axios.get(`/api/budget/${username}`, {
                headers: {
                    'Authorization': `Bearer ${token}`,
                }
            });
            setBudgetList(response.data);
            setError(null);
        } catch (error) {
            setError('Error fetching budget items. Please try again later.');
        } finally {
            setLoading(false);
        }
    };

    const fetchCategories = async () => {
        try {
            const response = await axios.get('/api/category', {
                headers: {
                    'Authorization': `Bearer ${token}`,
                }
            });
            setCategories(response.data);
        } catch (error) {
            setError('Error fetching categories. Please try again later.');
        }
    };

    useEffect(() => {
        fetchItems();
        fetchCategories();
    }, []);

    useEffect(() => {
        console.log('Categories state updated:', categories);
    }, [categories]);

    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };

    const getCategoryColorAndEmoji = (categoryId) => {
        const category = categories.find(cat => cat.categoryId === categoryId);

        console.log("cat ", category);

        if (category) {
            return {
                color: category.color,
                emoji: convertToEmoji(category.emojiUnicodeRepresentation) || ''
            };
        } else {
            return {
                color: '#F0F8FF',
                emoji: '❓'
            };
        }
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
                <h1>My Budget List</h1>
                {budgetList.length === 0 ? (
                    <Alert variant="info">No items in your budget list.</Alert>
                ) : (
                    <Row>
                        {budgetList.map((budget) => {
                            const {color, emoji} = getCategoryColorAndEmoji(budget.categoryId);

                            return (
                                <Col key={budget.budgetId} xs={12} sm={6} md={3} className="mb-4">
                                    <div
                                        style={{
                                            backgroundColor: color,
                                            padding: '15px',
                                            borderRadius: '8px',
                                            boxShadow: '0 2px 10px rgba(0, 0, 0, 0.1)',
                                        }}
                                    >
                                        <h5>{budget.name} {emoji}</h5>
                                        <p><strong>ID:</strong> {budget.budgetId}</p>
                                        <p><strong>Amount:</strong> ${budget.estimate}</p>
                                        <p><strong>Date:</strong> {budget.startDate}</p>
                                        <p><strong>Category ID:</strong> {budget.categoryId}</p>
                                    </div>
                                </Col>
                            );
                        })}
                    </Row>
                )}
            </div>
        </Container>
    );
};

export default BudgetListPage;
