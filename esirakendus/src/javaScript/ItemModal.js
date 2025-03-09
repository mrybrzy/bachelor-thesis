import React, {useEffect, useState} from 'react';
import axios from 'axios';
import {Button, Modal, Spinner} from 'react-bootstrap';

const ItemModal = ({show, onHide}) => {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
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

        //todo useri enda loodud kategooriad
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
        console.log("unicode string ", unicodeString);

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
        console.log(emoji);
        return emoji;
    };

    return (
        <Modal show={show} onHide={onHide} size="lg" centered>
            <Modal.Header closeButton>
                <Modal.Title>Item List</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {loading ? (
                    <div className="text-center">
                        <Spinner animation="border"/>
                    </div>
                ) : error ? (
                    <div className="text-center text-danger">
                        {error}
                    </div>
                ) : (
                    <div>
                        {items.length > 0 ? (
                            items.map(item => (
                                <div
                                    key={item.id}
                                    style={{
                                        backgroundColor: item.color || 'transparent',
                                        padding: '10px',
                                        margin: '5px 0',
                                        borderRadius: '5px',
                                    }}
                                >
                                    <strong>{item.name}</strong>
                                    <p>{convertToEmoji(item.emojiUnicodeRepresentation)}</p>
                                </div>
                            ))
                        ) : (
                            <div>No items found</div>
                        )}
                    </div>
                )}
            </Modal.Body>

            <Modal.Footer>
                <Button variant="secondary" onClick={onHide}>Close</Button>
            </Modal.Footer>
        </Modal>
    );
}

export default ItemModal;
