cmake_minimum_required(VERSION 3.22.1)
project("re2native")

add_library(re2native SHARED native-lib.cpp)

find_library(log-lib log)

target_link_libraries(re2native ${log-lib})
