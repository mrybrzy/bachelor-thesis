import React, {memo, useCallback, useEffect, useState} from "react";
import {Button, Card, Col, Form, Row} from "react-bootstrap";
import {getRequest} from "../authentication/Auth";
import {useTranslation} from "react-i18next";

const SearchBar = memo(({onSearch, currentParams, category, dates, type}) => {
    const [categories, setCategories] = useState([]);
    const [categoryId, setCategoryId] = useState(currentParams.categoryId);
    const [startDate, setStartDate] = useState(getDefaultStartDate(currentParams.startDate));
    const [endDate, setEndDate] = useState(getDefaultEndDate(currentParams.endDate));
    const [activeRange, setActiveRange] = useState("");
    const {t, ready} = useTranslation();
    const updateActiveRange = useCallback(() => {
        const now = new Date();

        const matchRange = (rangeStart, rangeEnd) =>
            startDate === formatDate(rangeStart) && endDate === formatDate(rangeEnd);

        const firstDayThisMonth = new Date(now.getFullYear(), now.getMonth(), 1);
        const lastDayThisMonth = new Date(now.getFullYear(), now.getMonth() + 1, 0);
        if (matchRange(firstDayThisMonth, lastDayThisMonth)) {
            setActiveRange("thisMonth");
            return;
        }

        const firstDayLastMonth = new Date(now.getFullYear(), now.getMonth() - 1, 1);
        const lastDayLastMonth = new Date(now.getFullYear(), now.getMonth(), 0);
        if (matchRange(firstDayLastMonth, lastDayLastMonth)) {
            setActiveRange("lastMonth");
            return;
        }

        const firstDayThisYear = new Date(now.getFullYear(), 0, 1);
        const lastDayThisYear = new Date(now.getFullYear(), 11, 31);
        if (matchRange(firstDayThisYear, lastDayThisYear)) {
            setActiveRange("thisYear");
            return;
        }

        const firstDayLastYear = new Date(now.getFullYear() - 1, 0, 1);
        const lastDayLastYear = new Date(now.getFullYear() - 1, 11, 31);
        if (matchRange(firstDayLastYear, lastDayLastYear)) {
            setActiveRange("lastYear");
            return;
        }

        setActiveRange("");
    }, [startDate, endDate]);

    useEffect(() => {
        updateActiveRange();
    }, [startDate, endDate, updateActiveRange]);


    useEffect(() => {
        setCategoryId(currentParams.categoryId);
        setStartDate(currentParams.startDate || "");
        setEndDate(currentParams.endDate || "");
    }, [currentParams]);

    const fetchCategories = useCallback(async () => {
        const response = await getRequest(`/api/category/${type}`);
        if (response.status === 200) {
            setCategories(response.data.map((item, index) => ({
                ...item,
                uniqueKey: item.id || `fallback-${index}`
            })));
        }
    }, [type]);

    useEffect(() => {
        fetchCategories();
    }, [fetchCategories]);
    if (!ready) return null;


    const handleSearch = (newStartDate = startDate, newEndDate = endDate) => {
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
                        <Col xs={12} md={3} lg={3} className="mb-3">
                            <Form.Group>
                                <Form.Label>{t('category.category')}</Form.Label>
                                <Form.Select value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
                                    <option value="">{t('category.selectCategory')}</option>
                                    {categories.map((cat) => (
                                        <option key={cat.uniqueKey} value={cat.categoryId}>
                                            {t(`category.${cat.categoryId}`, {defaultValue: cat.name})}
                                        </option>
                                    ))}
                                </Form.Select>
                            </Form.Group>
                        </Col>
                    )}
                    <Col xs={12} md={3} lg={3} className="mb-3">
                        <Form.Group>
                            <Form.Label>{t('date.startDate')}</Form.Label>
                            <Form.Control type="date" value={startDate} onChange={(e) => {
                                setStartDate(e.target.value);
                                setActiveRange("");
                            }}/>
                        </Form.Group>
                    </Col>
                    <Col xs={12} md={3} lg={3} className="mb-3">
                        <Form.Group>
                            <Form.Label>{t('date.endDate')}</Form.Label>
                            <Form.Control type="date" value={endDate} onChange={(e) => {
                                setEndDate(e.target.value);
                                setActiveRange("");
                            }}/>
                        </Form.Group>
                    </Col>
                    <Col xs={12} md={3} lg={3} className="mb-3">
                        <Form.Group>
                            <Form.Label>&nbsp;</Form.Label>
                            <Button variant="primary" className="w-100" onClick={() => handleSearch()}>
                                {t('search.search')}
                            </Button>
                        </Form.Group>
                    </Col>
                </Row>

                {dates && (
                    <Row className="align-items-center justify-content-center mt-3">
                        <Col xs={12} md={12} lg={12} className="text-center">
                            <div className="d-flex flex-wrap justify-content-center gap-2">
                                <Button
                                    variant={activeRange === "thisMonth" ? "primary" : "outline-primary"}
                                    onClick={selectThisMonth}
                                    className="flex-grow-1"
                                >
                                    {t('date.thisMonth')}
                                </Button>
                                <Button
                                    variant={activeRange === "lastMonth" ? "primary" : "outline-primary"}
                                    onClick={selectLastMonth}
                                    className="flex-grow-1"
                                >
                                    {t('date.lastMonth')}
                                </Button>
                                <Button
                                    variant={activeRange === "thisYear" ? "primary" : "outline-primary"}
                                    onClick={selectThisYear}
                                    className="flex-grow-1"
                                >
                                    {t('date.thisYear')}
                                </Button>
                                <Button
                                    variant={activeRange === "lastYear" ? "primary" : "outline-primary"}
                                    onClick={selectLastYear}
                                    className="flex-grow-1"
                                >
                                    {t('date.lastYear')}
                                </Button>
                            </div>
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
