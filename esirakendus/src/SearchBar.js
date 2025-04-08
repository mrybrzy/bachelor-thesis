import React, {useEffect, useState} from "react";
import {Button, Card, Col, Form, Row} from "react-bootstrap";
import {getRequest, getUser} from "./Auth";

const SearchBar = ({onSearch}) => { // todo budget page does not get parameters on onmounted
    const [categories, setCategories] = useState([]);
    const [categoryId, setCategoryId] = useState("");
    const [startDate, setStartDate] = useState(() => {
        const date = new Date();
        date.setDate(1);
        return date.toISOString().split("T")[0];
    });
    const [endDate, setEndDate] = useState(() => {
        let date = new Date();
        date.setMonth(date.getMonth() + 1);
        date.setDate(0);
        return date.toISOString().split("T")[0];
    });
    const [error, setError] = useState(null);


    useEffect(() => {
        fetchCategories();
    }, []);

    const fetchCategories = async () => {
        const user = await getUser();
        try {
            const response = await getRequest(`/api/category/default/${user}`);
            if (response.status === 200) {
                setCategories(response.data.map((item, index) => ({
                    ...item,
                    uniqueKey: item.id || `fallback-${index}`
                })));
                setError(null);
            }
        } catch (error) {
            setError('Error fetching items. Please try again later.');
        }
    };

    const handleSearch = () => {
        onSearch({
            categoryId,
            startDate,
            endDate,
        });
    };

    return (
        <Card className="p-3 my-3 border">
            <Form>
                <Row className="align-items-center">
                    <Col md={3}>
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
                    <Col md={3}>
                        <Form.Group>
                            <Form.Label>Start Date</Form.Label>
                            <Form.Control type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)}/>
                        </Form.Group>
                    </Col>
                    <Col md={3}>
                        <Form.Group>
                            <Form.Label>End Date</Form.Label>
                            <Form.Control type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)}/>
                        </Form.Group>
                    </Col>
                    <Col md={3} className="d-flex align-items-end">
                        <Button variant="primary" className="w-100" onClick={handleSearch}>Search</Button>
                    </Col>
                </Row>
            </Form>
        </Card>
    );
};

export default SearchBar;
