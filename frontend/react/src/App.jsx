import './App.css'
import SidebarWithHeader from "./components/shared/SideBar.jsx";
import {useEffect, useState} from "react";
import {getCustomers} from "./services/client.js";
import {Spinner, Text, Wrap, WrapItem} from "@chakra-ui/react";
import CardWithImage from "./components/Card.jsx";
import DrawerForm from "./components/DrawerForm.jsx";
import {errorNotification} from "./services/notification.js";

function App() {

    const [customers, setCustomers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [err, seterror] = useState("");

    const fetchCustomers = () => {
        setTimeout(() => {
            getCustomers().then(response => {
                setCustomers(response.data);
                console.log(response);
            }).catch(error => {
                console.log(error)
                seterror(error)
                errorNotification(
                    error.code,
                    error.response.data.message
                )
            }).finally(() => {
                setLoading(false);
            })
        }, 3000)
    }

    useEffect(() => {
        fetchCustomers();
    }, [])


    if (loading) {
        return (
            <SidebarWithHeader>
                <Spinner
                    thickness='4px'
                    speed='0.65s'
                    emptyColor='gray.200'
                    color='blue.500'
                    size='xl'
                />
            </SidebarWithHeader>
        )
    }

    if (err) {
        return (
            <SidebarWithHeader>
                <DrawerForm
                    fetchCustomers={fetchCustomers}
                />
                <Text mt={5}>
                    Oops there was an error
                </Text>
            </SidebarWithHeader>
        )
    }


    if (customers.length <= 0) {
        return (
            <SidebarWithHeader>
                <DrawerForm
                    fetchCustomers={fetchCustomers}
                />
                <Text mt={5}>
                    No Customers Found
                </Text>
            </SidebarWithHeader>
        )
    }

    console.log(customers)

    return (
        <SidebarWithHeader>
            <DrawerForm
                fetchCustomers={fetchCustomers}
            />
            <Wrap spacing='40px' justify='center'>
                {customers.map((customer, index) => (
                    <WrapItem key={index}>
                        <CardWithImage {...customer} />
                    </WrapItem>
                ))}
            </Wrap>
        </SidebarWithHeader>
    )

}

export default App
