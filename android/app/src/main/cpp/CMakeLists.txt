cmake_minimum_required(VERSION 3.22.1)
project("re2native")

file(GLOB_RECURSE RE2_GENERATED_SOURCES CONFIGURE_DEPENDS
    "${CMAKE_CURRENT_SOURCE_DIR}/generated/*.c"
)

add_library(re2native SHARED
    native-lib.cpp
    ${RE2_GENERATED_SOURCES}
)

target_include_directories(re2native PRIVATE
    "${CMAKE_CURRENT_SOURCE_DIR}"
    "${CMAKE_CURRENT_SOURCE_DIR}/generated"
)

target_compile_options(re2native PRIVATE -O1 -Wno-everything)

find_library(log-lib log)
target_link_libraries(re2native ${log-lib})
