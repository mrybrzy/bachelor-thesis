import React, {memo, useEffect, useState} from "react";
import {Button, Card, Col, Form, Row} from "react-bootstrap";
import {getRequest} from "./Auth";

const SearchBar = memo(({onSearch, currentParams, category, dates}) => {
    const [categories, setCategories] = useState([]);
    const [categoryId, setCategoryId] = useState(currentParams.categoryId);
    const [startDate, setStartDate] = useState(getDefaultStartDate(currentParams.startDate));
    const [endDate, setEndDate] = useState(getDefaultEndDate(currentParams.endDate));
    const [activeRange, setActiveRange] = useState("");

    useEffect(() => {
        fetchCategories();
    }, []);

    useEffect(() => {
        setCategoryId(currentParams.categoryId);
        setStartDate(getDefaultStartDate(currentParams.startDate));
        setEndDate(getDefaultEndDate(currentParams.endDate));
    }, [currentParams]);

    const fetchCategories = async () => {
        try {
            const response = await getRequest(`/api/category/all`);
            if (response.status === 200) {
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

    const handleSearch = (newStartDate = startDate, newEndDate = endDate) => {
        if (!newStartDate || !newEndDate) {
            alert("Please select both start and end dates.");
            return;
        }

        onSearch({
            categoryId,
            startDate: newStartDate,
            endDate: newEndDate,
        });
    };

    const selectThisMonth = () => {
        const now = new Date();
        const firstDay = new Date(now.getFullYear(), now.getMonth(), 1);
        const lastDay = new Date(now.getFullYear(), now.getMonth() + 1, 0);
        const start = formatDate(firstDay);
        const end = formatDate(lastDay);
        setStartDate(start);
        setEndDate(end);
        setActiveRange("thisMonth");
        handleSearch(start, end);
    };

    const selectLastMonth = () => {
        const now = new Date();
        const firstDay = new Date(now.getFullYear(), now.getMonth() - 1, 1);
        const lastDay = new Date(now.getFullYear(), now.getMonth(), 0);
        const start = formatDate(firstDay);
        const end = formatDate(lastDay);
        setStartDate(start);
        setEndDate(end);
        setActiveRange("lastMonth");
        handleSearch(start, end);
    };

    const selectThisYear = () => {
        const now = new Date();
        const firstDay = new Date(now.getFullYear(), 0, 1);
        const lastDay = new Date(now.getFullYear(), 11, 31);
        const start = formatDate(firstDay);
        const end = formatDate(lastDay);
        setStartDate(start);
        setEndDate(end);
        setActiveRange("thisYear");
        handleSearch(start, end);
    };

    const selectLastYear = () => {
        const now = new Date();
        const firstDay = new Date(now.getFullYear() - 1, 0, 1);
        const lastDay = new Date(now.getFullYear() - 1, 11, 31);
        const start = formatDate(firstDay);
        const end = formatDate(lastDay);
        setStartDate(start);
        setEndDate(end);
        setActiveRange("lastYear");
        handleSearch(start, end);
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
                            <Form.Control type="date" value={startDate} onChange={(e) => {
                                setStartDate(e.target.value);
                                setActiveRange("");
                            }}/>
                        </Form.Group>
                    </Col>
                    <Col md={4} lg={3} className="mb-3">
                        <Form.Group>
                            <Form.Label>End Date</Form.Label>
                            <Form.Control type="date" value={endDate} onChange={(e) => {
                                setEndDate(e.target.value);
                                setActiveRange("");
                            }}/>
                        </Form.Group>
                    </Col>
                    <Col md={4} lg={2} className="mb-3">
                        <Form.Group>
                            <Form.Label>&nbsp;</Form.Label>
                            <Button variant="primary" className="w-100" onClick={() => handleSearch()}>Search</Button>
                        </Form.Group>
                    </Col>
                </Row>

                {dates && (
                    <Row className="align-items-center justify-content-center">
                        <Col md={8}>
                            <Row className="justify-content-center">
                                <Col xs={6} sm={3} className="text-center">
                                    <Button variant={activeRange === "thisMonth" ? "secondary" : "link"}
                                            onClick={selectThisMonth}>This Month</Button>
                                </Col>
                                <Col xs={6} sm={3} className="text-center">
                                    <Button variant={activeRange === "lastMonth" ? "secondary" : "link"}
                                            onClick={selectLastMonth}>Last Month</Button>
                                </Col>
                                <Col xs={6} sm={3} className="text-center">
                                    <Button variant={activeRange === "thisYear" ? "secondary" : "link"}
                                            onClick={selectThisYear}>This Year</Button>
                                </Col>
                                <Col xs={6} sm={3} className="text-center">
                                    <Button variant={activeRange === "lastYear" ? "secondary" : "link"}
                                            onClick={selectLastYear}>Last Year</Button>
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
