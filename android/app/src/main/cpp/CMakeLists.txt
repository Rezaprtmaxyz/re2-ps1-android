cmake_minimum_required(VERSION 3.22.1)
project("re2native")

file(GLOB_RECURSE RE2_GENERATED_SOURCES CONFIGURE_DEPENDS
    "${CMAKE_CURRENT_SOURCE_DIR}/generated/*.c"
)

file(GLOB_RECURSE PSX_RUNTIME_SOURCES CONFIGURE_DEPENDS
    "${CMAKE_CURRENT_SOURCE_DIR}/psxrecomp/runtime/src/*.c"
)

list(FILTER PSX_RUNTIME_SOURCES EXCLUDE REGEX ".*(host_|_sdl|sdl_).*\\.c$")

file(GLOB_RECURSE PSX_RUNTIME_HEADERS CONFIGURE_DEPENDS
    "${CMAKE_CURRENT_SOURCE_DIR}/psxrecomp/*/psx_runtime.h"
    "${CMAKE_CURRENT_SOURCE_DIR}/psxrecomp/psx_runtime.h"
)

set(PSX_INCLUDE_DIRS "")
foreach(_header ${PSX_RUNTIME_HEADERS})
    get_filename_component(_dir "${_header}" DIRECTORY)
    list(APPEND PSX_INCLUDE_DIRS "${_dir}")
endforeach()
list(REMOVE_DUPLICATES PSX_INCLUDE_DIRS)

add_library(re2native SHARED
    native-lib.cpp
    ${RE2_GENERATED_SOURCES}
    ${PSX_RUNTIME_SOURCES}
)

target_include_directories(re2native PRIVATE
    "${CMAKE_CURRENT_SOURCE_DIR}"
    "${CMAKE_CURRENT_SOURCE_DIR}/generated"
    "${CMAKE_CURRENT_SOURCE_DIR}/psxrecomp"
    "${CMAKE_CURRENT_SOURCE_DIR}/psxrecomp/runtime/include"
    "${CMAKE_CURRENT_SOURCE_DIR}/psxrecomp/overlay_toolchain/include"
    ${PSX_INCLUDE_DIRS}
)

target_compile_options(re2native PRIVATE -O1 -Wno-everything)

find_library(log-lib log)
target_link_libraries(re2native ${log-lib})
