package com.christmastown.logistics;

import java.time.LocalDate;
import java.util.Set;

public class XmasTown {

    Set<Service> services;
    Set<Order> orders;

    record Service(String name, Members members, Locations locations) { }

    record Members(Set<Operator> operators) { }
    record Locations(Set<Location> locations) { }

    record Child(String name, int age, Address address) { }

    record Letter(String code, LocalDate receptionDate, Child emitter, RequestedItem wish, Reader reader) { }

    record RequestedItem(String name,
                         int quantity,
                         Set<Letter> letters,
                         Maker maker,
                         Checker checker,
                         LocalDate dueOnDate
                        ) { }

    record Sent(String sentCode, LocalDate sentDate, Child child, Sender sender, Location sentFrom, Parcel parcel) { }

    record Parcel(String code, double weight){}

    record Order(String code, Status status){ }

    record Address(String address){ }

    record Location(String location){ }

    interface Operator { String name();}
    record Maker(String name) implements Operator {}
    record Checker(String name) implements Operator {}
    record Sender(String name) implements Operator {}
    record Reader(String name) implements Operator {}

    enum Status {NEW, ACCEPTED, REJECTED, DONE, DISPATCHED, DELIVERED}


}
