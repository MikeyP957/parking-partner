package com.parkingpartner.domain

fun plate(number: String = "ABC123", jurisdiction: String = "US-WA") = LicensePlate(jurisdiction, number)

fun vehicle(type: VehicleType, plate: LicensePlate = plate(), id: Int = 1) = Vehicle(id, plate, type)

fun motorcycle(plate: LicensePlate = plate()) = vehicle(VehicleType.MOTORCYCLE, plate)
fun car(plate: LicensePlate = plate()) = vehicle(VehicleType.CAR, plate)
fun truck(plate: LicensePlate = plate()) = vehicle(VehicleType.TRUCK, plate)

fun spot(size: SpotSize = SpotSize.MEDIUM, id: String = "L1-S1") = Spot(id, size)

fun level(floor: Int, vararg sizes: SpotSize) =
    Level(floor, sizes.mapIndexed { i, size -> spot(size, "L$floor-S${i + 1}") })

fun parkingLot(vararg levels: Level) = ParkingLot("lot-1", levels.toList())
