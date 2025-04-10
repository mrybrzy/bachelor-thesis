import React, {memo, useEffect, useState} from "react";
import {Button, Card, Col, Form, Row} from "react-bootstrap";
import {getRequest, getUser} from "./Auth";

const SearchBar = memo(({onSearch, currentParams, category, dates}) => {
    const [categories, setCategories] = useState([]);
    const [categoryId, setCategoryId] = useState(currentParams.categoryId);
    const [startDate, setStartDate] = useState(getDefaultStartDate(currentParams.startDate));
    const [endDate, setEndDate] = useState(getDefaultEndDate(currentParams.endDate));

    useEffect(() => {
        fetchCategories();
    }, []);

    useEffect(() => {
        setCategoryId(currentParams.categoryId);
        setStartDate(getDefaultStartDate(currentParams.startDate));
        setEndDate(getDefaultEndDate(currentParams.endDate));
    }, [currentParams]);

    const fetchCategories = async () => {
        const user = await getUser();
        try {
            const response = await getRequest(`/api/category/default/${user}`);
            if (response.status === 200 && response.data) {
                setCategories(response.data.map((item, index) => ({
                    ...item,
                    uniqueKey: item.id || `fallback-${index}`
                })));
            } else {
                console.error("Failed to fetch categories. Response status:", response.status);
            }
        } catch (error) {
            console.error("Error fetching categories", error);
        }
    };

    const handleSearch = () => {
        onSearch({
            categoryId,
            startDate,
            endDate,
        });
    };

    const getToday = () => {
        const today = new Date();
        const todayString = today.toISOString().split('T')[0];
        setStartDate(todayString);
        setEndDate(todayString);
        handleSearch();
    };

    const getYesterday = () => {
        const yesterday = new Date();
        yesterday.setDate(yesterday.getDate() - 1);
        const yesterdayString = yesterday.toISOString().split('T')[0];
        setStartDate(yesterdayString);
        setEndDate(yesterdayString);
        handleSearch();
    };

    const getLastMonth = () => {
        const now = new Date();
        const firstDayLastMonth = new Date(now.getFullYear(), now.getMonth() - 1, 1);
        const lastDayLastMonth = new Date(now.getFullYear(), now.getMonth(), 0);
        setStartDate(formatDate(firstDayLastMonth));
        setEndDate(formatDate(lastDayLastMonth));
        handleSearch();
    };

    const getLastYear = () => {
        const now = new Date();
        const firstDayLastYear = new Date(now.getFullYear() - 1, 0, 1);
        const lastDayLastYear = new Date(now.getFullYear() - 1, 11, 31);
        setStartDate(formatDate(firstDayLastYear));
        setEndDate(formatDate(lastDayLastYear));
        handleSearch();
    };

    const formatDate = (date) => {
        return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
    };

    return (
        <Card className="p-4 my-4 border shadow-sm">
            <Form>
                <Row className="align-items-center justify-content-center">
                    {category && (
                        <Col md={4} lg={3} className="mb-3">
                            <Form.Group>
                                <Form.Label>Category</Form.Label>
                                <Form.Select value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
                                    <option value="">Select a category</option>
                                    {categories.map((cat) => (
                                        <option key={cat.uniqueKey} value={cat.categoryId}>{cat.name}</option>
                                    ))}
                                </Form.Select>
                            </Form.Group>
                        </Col>
                    )}
                    <Col md={4} lg={3} className="mb-3">
                        <Form.Group>
                            <Form.Label>Start Date</Form.Label>
                            <Form.Control type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)}/>
                        </Form.Group>
                    </Col>
                    <Col md={4} lg={3} className="mb-3">
                        <Form.Group>
                            <Form.Label>End Date</Form.Label>
                            <Form.Control type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)}/>
                        </Form.Group>
                    </Col>
                    <Col md={4} lg={2} className="mb-3">
                        <Form.Group>
                            <Form.Label>&nbsp;</Form.Label>
                            <Button variant="primary" className="w-100" onClick={handleSearch}>Search</Button>
                        </Form.Group>
                    </Col>
                </Row>

                {(dates) && (
                    <Row className="align-items-center justify-content-center">
                        <Col md={8}>
                            <Row className="justify-content-center">
                                <Col xs={6} sm={3} className="text-center">
                                    <Button variant="link" onClick={getToday}>Today</Button>
                                </Col>
                                <Col xs={6} sm={3} className="text-center">
                                    <Button variant="link" onClick={getYesterday}>Yesterday</Button>
                                </Col>
                                <Col xs={6} sm={3} className="text-center">
                                    <Button variant="link" onClick={getLastMonth}>Last Month</Button>
                                </Col>
                                <Col xs={6} sm={3} className="text-center">
                                    <Button variant="link" onClick={getLastYear}>Last Year</Button>
                                </Col>
                            </Row>
                        </Col>
                    </Row>
                )}
            </Form>
        </Card>
    );
});

export default SearchBar;

function getDefaultStartDate(date) {
    if (date) return date;
    const now = new Date();
    return `${now.getFullYear()}-01-01`;
}

function getDefaultEndDate(date) {
    if (date) return date;
    const now = new Date();
    const lastDay = new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${lastDay}`;
}
