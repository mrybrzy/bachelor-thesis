import React, {useEffect, useState} from 'react';
import axios from 'axios';
import {Button, Card, Col, Row, Spinner} from 'react-bootstrap';
import DialogModal from './DialogModal';
import FormComponent from "./FormComponent";


const CategoryItemModal = ({show, onHide}) => {
    const [items, setItems] = useState([]);
    // todo it is not modal anymore, maybe change logic
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [chosenCategory, setCategory] = useState(null);
    const [showModal, setShowModal] = useState(false);

    useEffect(() => {
        if (!show) {
            return;
        }

        const token = localStorage.getItem('token');
        if (!token) {
            setError("No token found");
            setLoading(false);
            return;
        }

        const fetchItems = async () => {
            setLoading(true);
            try {
                const response = await axios.get('/api/category', {
                    headers: {
                        'Authorization': `Bearer ${token}`,
                    }
                });
                setItems(response.data);
                setError(null);
            } catch (error) {
                setError('Error fetching items. Please try again later.');
            } finally {
                setLoading(false);
            }
        };

        fetchItems();

        return () => {
            setItems([]);
            setError(null);
        };
    }, [show]);

    const convertToEmoji = (unicodeString) => {
        if (!unicodeString) return '';

        const unicodeArray = unicodeString
            .split("\\u{")
            .filter(Boolean)
            .map(code => {
                const codePoint = parseInt(code.replace("}", ""), 16);
                return isNaN(codePoint) ? null : codePoint;
            })
            .filter(codePoint => codePoint !== null);

        if (unicodeArray.length === 0) {
            console.error("Invalid Unicode string or no valid code points");
            return '';
        }

        const emoji = String.fromCodePoint(...unicodeArray);
        return emoji;
    };
    useEffect(() => {
        if (chosenCategory) {
            console.log(chosenCategory);
        }
    }, [chosenCategory]);

    const handleCategoryClick = (category) => {
        setCategory(category);
        onHide();
    };
    const handleShow = () => setShowModal(true);
    const handleClose = () => setShowModal(false);

    return (
        <div className="container mt-4">
            <div className="text-center w-100 mb-4">
                <Button variant="primary" onClick={handleShow}>
                    Create your own
                </Button>
                <DialogModal
                    show={showModal}
                    handleClose={handleClose}
                    modalBody={<FormComponent/>}
                />
            </div>
            {loading && (
                <div className="text-center">
                    <Spinner animation="border"/>
                </div>
            )}

            <Row>
                {!loading && items?.length > 0 && (
                    items.map((item, index) => (
                        <Col key={item.id || index} md={4} className="mb-4">
                            <Card
                                style={{
                                    backgroundColor: item.color || "transparent",
                                    padding: "10px",
                                    display: 'flex',
                                    justifyContent: 'center',
                                    alignItems: 'center',
                                    cursor: 'pointer',
                                }}
                                onClick={() => handleCategoryClick(item)}
                            >
                                <Card.Body className="text-center">
                                    <strong>{item.name}</strong>
                                    <div>{convertToEmoji(item.emojiUnicodeRepresentation) || ""}</div>
                                </Card.Body>
                            </Card>
                        </Col>
                    ))
                )}

                {!loading && (!items || items.length === 0) && (
                    <div className="text-center col-12">No items found</div>
                )}
            </Row>

        </div>
    );
};


export default CategoryItemModal;
